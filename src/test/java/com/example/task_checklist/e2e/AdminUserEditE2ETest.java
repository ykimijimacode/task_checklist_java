
package com.example.task_checklist.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.FormData;
import com.microsoft.playwright.options.RequestOptions;

@SpringBootTest
class AdminUserEditE2ETest extends E2EBaseTest {

    private static final String EDIT_EMAIL =
            "admin-edit-e2e@example.com";

    private static final String DUPLICATE_EMAIL =
            "e2e-user1@example.com";

    private Long targetUserId;

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void prepareTestData() {
        testDataHelper.cleanup();
        cleanupTargetUser();

        // 編集対象ユーザーを作成
        testDataHelper.createUser(
                "編集対象ユーザー",
                EDIT_EMAIL,
                true,
                true,
                LocalTime.of(23, 59)
        );

        targetUserId = findUserId(EDIT_EMAIL);

        // 重複メール確認用ユーザー
        testDataHelper.createUsersWithoutCleanup(1);

        // 管理者を追加
        testDataHelper.createAdminUserWithoutCleanup();
    }

    @AfterEach
    void cleanupTestData() {
        cleanupTargetUser();
        testDataHelper.cleanup();
    }

    /**
     * 編集画面の初期表示
     */
    @Test
    void userEditDisplayTest() {
        openEditPage();

        assertThat(page.getByText(
                String.valueOf(targetUserId),
                new Page.GetByTextOptions().setExact(true)
        )).isVisible();

        assertThat(page.locator("#name"))
                .hasValue("編集対象ユーザー");

        assertThat(page.locator("#email"))
                .hasValue(EDIT_EMAIL);

        assertThat(page.locator("#role"))
                .hasValue("user");

        // 編集時はパスワード欄を表示しない
        assertThat(page.locator("#password")).hasCount(0);

        // 削除ボタンが表示される
        assertThat(page.locator("#deleteModalOpen")).isVisible();
    }

    /**
     * ユーザー情報の更新
     */
    @Test
    void userEditSuccessTest() {
        openEditPage();

        page.locator("#name").fill("更新後ユーザー");
        page.locator("#email").fill("e2e-user-updated-edit-e2e@example.com");
        page.locator("#role").selectOption("admin");

        submitForm();

        page.waitForURL(BASE_URL + "/admin/user/list");

        searchUser("更新後ユーザー");

        Locator userRow = findUserRow("e2e-user-updated-edit-e2e@example.com");

        assertThat(userRow).hasCount(1);
        assertThat(userRow).containsText("更新後ユーザー");
        assertThat(userRow).containsText("e2e-user-updated-edit-e2e@example.com");
        assertThat(userRow).containsText("管理者");
    }

    /**
     * バリデーション
     */
    @Test
    void userEditValidationTest() {
        openEditPage();

        page.locator("#userForm").evaluate(
                "form => form.noValidate = true"
        );
        // 名前の必須チェック
        page.locator("#name").fill("");
        submitForm();

        assertThat(page.locator("#name\\.errors"))
                .hasText("名前を入力してください");

        page.locator("#userForm").evaluate(
                "form => form.noValidate = true"
        );

        // メールアドレスの形式チェック
        page.locator("#name").fill("バリデーションテスト");
        page.locator("#email").fill("invalid-email");

        submitForm();

        assertThat(page.locator("#email\\.errors"))
                .hasText("メールアドレスの形式が正しくありません");
    }

    /**
     * メールアドレス重複
     */
    @Test
    void userEditDuplicateEmailTest() {
        openEditPage();

        page.locator("#email").fill(DUPLICATE_EMAIL);

        submitForm();

        assertThat(page.locator("#email\\.errors"))
                .isVisible();

        // 編集対象のメールアドレスが変更されていないことを確認
        String email = findUserEmail(targetUserId);

        assertEquals(EDIT_EMAIL, email);
    }

    /**
     * キャンセル
     */
    @Test
    void userEditCancelTest() {
        openEditPage();

        page.locator("#name").fill("キャンセルテスト");

        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("キャンセル")
        ).click();

        page.waitForURL(BASE_URL + "/admin/user/list");
    }

    /**
     * 編集画面からユーザー削除
     */
    @Test
    void userEditDeleteTest() {
        openEditPage();

        page.locator("#deleteModalOpen").click();

        assertThat(page.locator("#deleteModal")).isVisible();

        page.locator("#deleteModal button[type='submit']").click();

        page.waitForURL(BASE_URL + "/admin/user/list");

        assertEquals(0, countActiveUser(EDIT_EMAIL));
    }


    /**
     * 一般ユーザーは管理者ユーザー一覧にアクセスできない
     */
    @Test
    void userCannotAccessAdminUserListTest() {
        loginAsNormalUser();

        Response response = page.navigate(
                BASE_URL + "/admin/user/list"
        );

        assertEquals(403, response.status());
    }

    /**
     * 一般ユーザーはユーザー登録画面にアクセスできない
     */
    @Test
    void userCannotAccessAdminUserNewTest() {
        loginAsNormalUser();

        Response response = page.navigate(
                BASE_URL + "/admin/user/new"
        );

        assertEquals(403, response.status());
    }

    /**
     * 一般ユーザーはユーザー編集画面にアクセスできない
     */
    @Test
    void userCannotAccessAdminUserEditTest() {
        loginAsNormalUser();

        Response response = page.navigate(
                BASE_URL + "/admin/user/edit?id=1"
        );

        assertEquals(403, response.status());
    }

    @Test
    void userEditInvalidRoleTest() {
        openEditPage();

        page.locator("#role").evaluate("""
            select => {
                const option = new Option("不正ロール", "invalid");
                select.add(option);
                select.value = "invalid";
            }
            """);

        submitForm();

        assertThat(page.locator("#role\\.errors"))
                .hasText("ロールの指定が正しくありません");

        // DB上のロールが変更されていないこと
        String role = findUserRole(targetUserId);
        assertEquals("user", role);
    }

    /**
     * 存在しないIDでの更新
     */
    @Test
    void userEditInvalidIdTest() {
        openEditPage();

        page.locator("#name").fill("不正IDテスト");
        page.locator("#email").fill("invalid-id-test@example.com");

        page.locator("#userForm input[name='id']")
                .first()
                .evaluate("input => input.value = '999999999'");

        Response response = page.waitForResponse(
                res -> res.url().contains("/admin/user/update")
                        && res.request().method().equals("POST"),
                this::submitForm
        );

        assertEquals(404, response.status());

        assertEquals("編集対象ユーザー", findUserName(targetUserId));
        assertEquals(EDIT_EMAIL, findUserEmail(targetUserId));
    }

    /**
     * 存在しないIDでの削除
     */
    @Test
    void userDeleteInvalidIdTest() {
        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        page.navigate(BASE_URL + "/admin/user/list");

        // 削除モーダルを開く
        page.locator(".deleteModalOpen").first().click();

        // hidden IDを存在しないIDに変更
        page.locator("#deleteUserId")
                .evaluate("input => input.value = '999999999'");

        Response response = page.waitForResponse(
                res -> res.url().contains("/admin/user/delete")
                        && res.request().method().equals("POST"),
                () -> page.locator("#deleteModal button[type='submit']").click()
        );

        assertEquals(404, response.status());

        // 編集対象ユーザーが削除されていないこと
        assertEquals(1, countActiveUser(EDIT_EMAIL));
    }

    /**
     * 一般ユーザーのAPI制限
     */
    @Test
    void userCannotCreateAdminUserTest() {
        loginAsNormalUser();

        String csrfToken = page.locator(
                "input[name='_csrf']"
        ).first().getAttribute("value");

        APIResponse response = page.request().post(
                BASE_URL + "/admin/user/create",
                RequestOptions.create()
                        .setForm(
                                FormData.create()
                                        .set("_csrf", csrfToken)
                                        .set("name", "不正登録ユーザー")
                                        .set("email", "unauthorized@example.com")
                                        .set("password", "password123")
                                        .set("role", "user")
                        )
        );

        assertEquals(403, response.status());
    }

    @Test
    void userCannotUpdateAdminUserTest() {
        loginAsNormalUser();

        String csrfToken = page.locator(
                "input[name='_csrf']"
        ).first().getAttribute("value");

        APIResponse response = page.request().post(
                BASE_URL + "/admin/user/update",
                RequestOptions.create()
                        .setForm(
                                FormData.create()
                                        .set("_csrf", csrfToken)
                                        .set("id", "対象ユーザーID")
                                        .set("name", "不正更新ユーザー")
                                        .set("email", "unauthorized@example.com")
                                        .set("role", "admin")
                        )
        );

        assertEquals(403, response.status());
    }

    @Test
    void userCannotDeleteAdminUserTest() {
        loginAsNormalUser();

        String csrfToken = page.locator(
                "input[name='_csrf']"
        ).first().getAttribute("value");

        APIResponse response = page.request().post(
                BASE_URL + "/admin/user/delete",
                RequestOptions.create()
                        .setForm(
                                FormData.create()
                                        .set("_csrf", csrfToken)
                                        .set("id", "対象ユーザーID")
                        )
        );

        assertEquals(403, response.status());
    }

    /**
     * 一般ユーザーでログイン
     */
    private void loginAsNormalUser() {
        login(
                testDataHelper.getEmailNotAdmin(),
                testDataHelper.getPassword()
        );
    }

    /**
     * 編集画面を開く
     */
    private void openEditPage() {
        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        page.navigate(
                BASE_URL + "/admin/user/edit?id=" + targetUserId
        );
    }

    /**
     * フォーム送信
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
     * メールアドレスからユーザーIDを取得
     */
    private Long findUserId(String email) {
        return jdbcClient.sql("""
                SELECT id
                FROM users
                WHERE email = :email
                  AND discarded_at IS NULL
                """)
                .param("email", email)
                .query(Long.class)
                .single();
    }

    /**
     * ユーザーIDからメールアドレスを取得
     */
    private String findUserEmail(Long id) {
        return jdbcClient.sql("""
                SELECT email
                FROM users
                WHERE id = :id
                """)
                .param("id", id)
                .query(String.class)
                .single();
    }

    private String findUserName(Long id) {
        return jdbcClient.sql("""
                SELECT name
                FROM users
                WHERE id = :id
                """)
                .param("id", id)
                .query(String.class)
                .single();
    }

    /**
     * 有効なユーザー数を取得
     */
    private int countActiveUser(String email) {
        return jdbcClient.sql("""
                SELECT COUNT(*)
                FROM users
                WHERE email = :email
                  AND discarded_at IS NULL
                """)
                .param("email", email)
                .query(Integer.class)
                .single();
    }

    /**
     * 編集テスト用ユーザーを削除
     */
    private void cleanupTargetUser() {
        jdbcClient.sql("""
                DELETE FROM users
                WHERE email = :email
                """)
                .param("email", EDIT_EMAIL)
                .update();
    }

    private String findUserRole(Long id) {
        return jdbcClient.sql("""
                SELECT role
                FROM users
                WHERE id = :id
                """)
                .param("id", id)
                .query(String.class)
                .single();
    }
}
