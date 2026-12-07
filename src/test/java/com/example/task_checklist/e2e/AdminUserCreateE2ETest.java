
package com.example.task_checklist.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.time.LocalTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

@SpringBootTest
class AdminUserCreateE2ETest extends E2EBaseTest {

    private static final String CREATE_EMAIL =
            "admin-create-e2e@example.com";

    private static final String DUPLICATE_EMAIL =
            "admin-duplicate-e2e@example.com";

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void prepareTestData() {
        testDataHelper.cleanup();
        cleanupCreatedUsers();
    }

    @AfterEach
    void cleanupTestData() {
        cleanupCreatedUsers();
        testDataHelper.cleanup();
    }

    /**
     * 新規登録画面の初期表示
     */
    @Test
    void userCreateDisplayTest() {
        openNewUserPage();

        assertThat(page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("ユーザー登録")
        )).isVisible();

        assertThat(page.locator("#name")).isVisible();
        assertThat(page.locator("#email")).isVisible();
        assertThat(page.locator("#password")).isVisible();

        assertThat(page.locator("#role")).hasValue("user");

        assertThat(page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("保存")
        )).isVisible();

        assertThat(page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("キャンセル")
        )).isVisible();
    }

    /**
     * 一般ユーザーの登録
     */
    @Test
    void userCreateSuccessTest() {
        openNewUserPage();

        page.locator("#name").fill("登録テストユーザー");
        page.locator("#email").fill(CREATE_EMAIL);
        page.locator("#password").fill("test-password");
        page.locator("#role").selectOption("user");

        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("保存")
        ).click();

        page.waitForURL(BASE_URL + "/admin/user/list");

        // 登録したユーザーを検索
        searchUser("登録テストユーザー");

        Locator userRow = findUserRow(CREATE_EMAIL);

        assertThat(userRow).hasCount(1);
        assertThat(userRow).containsText("登録テストユーザー");
    }

    /**
     * 管理者の登録
     */
    @Test
    void adminCreateSuccessTest() {
        openNewUserPage();

        page.locator("#name").fill("管理者登録テスト");
        page.locator("#email").fill(CREATE_EMAIL);
        page.locator("#password").fill("test-password");
        page.locator("#role").selectOption("admin");

        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("保存")
        ).click();

        page.waitForURL(BASE_URL + "/admin/user/list");

        searchUser("管理者登録テスト");

        Locator userRow = findUserRow(CREATE_EMAIL);

        assertThat(userRow).hasCount(1);
        assertThat(userRow).containsText("管理者登録テスト");
    }

    /**
     * バリデーション
     */
    @Test
    void userCreateValidationTest() {
        openNewUserPage();

        // ブラウザ側のHTMLバリデーションを無効化し、
        // Spring側のバリデーションを確認する
        page.locator("#userForm").evaluate(
                "form => form.noValidate = true"
        );

        // 全項目空欄
        submitForm();

        assertThat(page.locator("#name\\.errors"))
                .hasText("名前を入力してください");

        assertThat(page.locator("#email\\.errors"))
                .hasText("メールアドレスを入力してください");

        assertThat(page.locator("#password\\.errors"))
                .hasText("パスワードは8文字以上で入力してください");


        page.locator("#userForm").evaluate(
                "form => form.noValidate = true"
        );

        // メールアドレス形式
        page.locator("#name").fill("バリデーションテスト");
        page.locator("#email").fill("invalid-email");
        page.locator("#password").fill("test-password");

        submitForm();

        assertThat(page.locator("#email\\.errors"))
                .hasText("メールアドレスの形式が正しくありません");


        page.locator("#userForm").evaluate(
                "form => form.noValidate = true"
        );

        // パスワードの文字数
        page.locator("#email").fill("validation-e2e@example.com");
        page.locator("#password").fill("1234567");

        submitForm();

        assertThat(page.locator("#password\\.errors"))
                .hasText("パスワードは8文字以上で入力してください");
    }

    /**
     * メールアドレス重複
     */
    @Test
    void userCreateDuplicateEmailTest() {
        // 重複確認用の既存ユーザーを作成
        testDataHelper.createUser(
                "既存ユーザー",
                DUPLICATE_EMAIL,
                true,
                true,
                LocalTime.of(23, 59)
        );

        // 管理者を作成してログイン
        openNewUserPage();

        page.locator("#name").fill("重複テストユーザー");
        page.locator("#email").fill(DUPLICATE_EMAIL);
        page.locator("#password").fill("test-password");
        page.locator("#role").selectOption("user");

        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("保存")
        ).click();

        assertThat(page.locator(".text-red-500"))
                .containsText("メールアドレス");
    }

    /**
     * キャンセル
     */
    @Test
    void userCreateCancelTest() {
        openNewUserPage();

        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("キャンセル")
        ).click();

        page.waitForURL(BASE_URL + "/admin/user/list");
    }

    /**
     * 管理者でログインして新規登録画面を開く
     */
    private void openNewUserPage() {
        testDataHelper.createAdminUser();

        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        page.navigate(BASE_URL + "/admin/user/new");
    }

    /**
     * 登録フォームを送信
     */
    private void submitForm() {
        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("保存")
        ).click();
    }

    /**
     * 一覧の名前検索
     */
    private void searchUser(String name) {
        page.locator("#name").fill(name);
        page.locator("#searchButton").click();

        page.waitForURL(url ->
                url.contains("/admin/user/list")
                        && url.contains("name=")
        );
    }

    /**
     * メールアドレスから一覧の行を取得
     */
    private Locator findUserRow(String email) {
        return page.locator("tbody tr")
                .filter(new Locator.FilterOptions().setHasText(email));
    }

    /**
     * E2E登録ユーザーの削除
     */
    private void cleanupCreatedUsers() {
        jdbcClient.sql("""
                DELETE FROM users
                WHERE email = :createEmail
                   OR email = :duplicateEmail
                """)
                .param("createEmail", CREATE_EMAIL)
                .param("duplicateEmail", DUPLICATE_EMAIL)
                .update();
    }
}
