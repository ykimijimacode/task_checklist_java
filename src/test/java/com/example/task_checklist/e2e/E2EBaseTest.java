package com.example.task_checklist.e2e;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.example.task_checklist.TaskChecklistApplication;
import com.example.task_checklist.config.E2ETimeConfig;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

@SpringBootTest(
    classes = TaskChecklistApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT
)
@Import(E2ETimeConfig.class)
public abstract class E2EBaseTest {

    protected Playwright playwright;
    protected Browser browser;
    protected Page page;

    protected static final String BASE_URL = "http://localhost:8080";

    @BeforeEach
    void setUpBrowser() {

        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
        );

        page = browser.newPage();
    }

    @AfterEach
    void tearDownBrowser() {

        if (browser != null) {
            browser.close();
        }

        if (playwright != null) {
            playwright.close();
        }
    }

    /**
     * ログインする。
     */
    protected void login(String email, String password) {

        page.clock().setFixedTime("2026-11-01T00:00:00+09:00");

        page.navigate(BASE_URL + "/login");

        page.locator("input[name='username']").fill(email);
        page.locator("input[name='password']").fill(password);

        page.locator("button[type='submit']").click();

        page.waitForURL(BASE_URL + "/dashboard");
    }
}