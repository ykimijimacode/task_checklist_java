package com.example.task_checklist.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

class LoginE2ETest extends E2EBaseTest {

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @BeforeEach
    void prepareTestData() {
        testDataHelper.cleanup();
        testDataHelper.createAdminUserWithoutCleanup();
    }

    @AfterEach
    void cleanupTestData() {
        testDataHelper.cleanup();
    }

    @Test
    void ログイン画面が表示される() {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                    .setHeadless(false)
            );

            Page page = browser.newPage();

            page.navigate("http://localhost:8080/login");

            assertTrue(page.title().equals("REMINDER"));
            assertTrue(page.getByRole(
                com.microsoft.playwright.options.AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Login")
            ).isVisible());

            assertTrue(page.getByPlaceholder("Email").isVisible());
            assertTrue(page.getByPlaceholder("Password").isVisible());

            assertTrue(page.getByRole(
                com.microsoft.playwright.options.AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Login")
            ).isVisible());

            browser.close();
        }
    }

    @Test
    void ログインフォームに入力できる() {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                    .setHeadless(false)
            );

            Page page = browser.newPage();

            page.navigate("http://localhost:8080/login");

            page.getByPlaceholder("Email")
                .fill("test@example.com");

            page.getByPlaceholder("Password")
                .fill("test-password");

            assertEquals(
                "test@example.com",
                page.getByPlaceholder("Email").inputValue()
            );

            assertEquals(
                "test-password",
                page.getByPlaceholder("Password").inputValue()
            );

            page.waitForTimeout(3000);

            browser.close();
        }
    }

    @Test
    void 正しいログイン情報を入力するとダッシュボードに遷移する() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );

            Page page = browser.newPage();

            page.navigate("http://localhost:8080/login");

            // ログイン情報を入力
            page.getByPlaceholder("Email")
                    .fill(testDataHelper.getEmail());

            page.getByPlaceholder("Password")
                    .fill(testDataHelper.getPassword());

            // ログイン
            page.getByRole(
                    AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Login")
            ).click();

            // ダッシュボードへの遷移を待つ
            page.waitForURL("**/dashboard");

            // 遷移先を確認
            assertTrue(page.url().endsWith("/dashboard"));

            browser.close();
        }
    }

    @Test
    void メールアドレスの形式が不正なら送信されない() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );

            Page page = browser.newPage();
            page.navigate("http://localhost:8080/login");

            page.getByPlaceholder("Email").fill("invalid-email");
            page.getByPlaceholder("Password").fill("e2e-password");

            boolean isTypeMismatch = (boolean) page.locator("input[name='username']")
                    .evaluate("(element) => element.validity.typeMismatch");

            assertTrue(isTypeMismatch);

            page.getByRole(
                    AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Login")
            ).click();

            // ブラウザ側で送信が阻止されるため、ログイン画面に留まる
            assertTrue(page.url().endsWith("/login"));

            browser.close();
        }
    }

    @Test
    void 存在しないメールアドレスではログインできない() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );

            Page page = browser.newPage();
            page.navigate("http://localhost:8080/login");

            page.getByPlaceholder("Email").fill("unknown@example.com");
            page.getByPlaceholder("Password").fill("e2e-password");

            page.getByRole(
                    AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Login")
            ).click();

            assertTrue(page.getByText(
                    "メールアドレスまたはパスワードが正しくありません。"
            ).isVisible());

            assertTrue(page.url().endsWith("/login"));

            browser.close();
        }
    }

    @Test
    void 間違ったパスワードではログインできない() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );

            Page page = browser.newPage();
            page.navigate("http://localhost:8080/login");

            page.getByPlaceholder("Email").fill("e2e-user@example.com");
            page.getByPlaceholder("Password").fill("wrong-password");

            page.getByRole(
                    AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Login")
            ).click();

            assertTrue(page.getByText(
                    "メールアドレスまたはパスワードが正しくありません。"
            ).isVisible());

            assertTrue(page.url().endsWith("/login"));

            browser.close();
        }
    }

    @Test
    void 未ログインでダッシュボードにアクセスするとログイン画面に遷移する() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );

            Page page = browser.newPage();

            page.navigate("http://localhost:8080/dashboard");

            assertTrue(page.url().endsWith("/login"));

            browser.close();
        }
    }

    @Test
    void 未ログインでタスクAPIにアクセスすると401を返す() {
        try (Playwright playwright = Playwright.create()) {
            APIResponse response = playwright.request()
                    .newContext()
                    .get("http://localhost:8080/api/v1/tasks/calendar_event");

            assertEquals(401, response.status());
        }
    }
}