package com.example.task_checklist.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

class AdminUserListE2ETest extends E2EBaseTest {

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @AfterEach
    void cleanupTestData() {
        testDataHelper.cleanup();
    }

    /**
     * 一覧表示と1ページあたりの表示件数
     */
    @Test
    void userListDisplayTest() {
        createAdminAndUsers(12);

        openUserList();

        // 見出し
        assertThat(page.getByText("ユーザー一覧")).isVisible();

        // テーブルヘッダー
        assertThat(page.getByRole(AriaRole.COLUMNHEADER, new Page.GetByRoleOptions().setName("ID"))).isVisible();
        assertThat(page.getByRole(AriaRole.COLUMNHEADER, new Page.GetByRoleOptions().setName("名前"))).isVisible();
        assertThat(page.getByRole(AriaRole.COLUMNHEADER, new Page.GetByRoleOptions().setName("Email"))).isVisible();
        assertThat(page.getByRole(AriaRole.COLUMNHEADER, new Page.GetByRoleOptions().setName("権限"))).isVisible();
        assertThat(page.getByRole(AriaRole.COLUMNHEADER, new Page.GetByRoleOptions().setName("削除"))).isVisible();

        // 1ページ目は10件
        assertThat(page.locator("tbody tr")).hasCount(10);

        // 新規作成ボタン
        assertThat(page.locator("#newButton")).isVisible();
    }

    /**
     * 名前検索
     */
    @Test
    void userNameSearchTest() {
        createAdminAndUsers(12);

        openUserList();

        page.locator("#name").fill("E2Eテストユーザー1");
        page.locator("#searchButton").click();

        // 部分一致なので1, 10, 11, 12 の4件
        assertThat(page.locator("tbody tr")).hasCount(4);

        assertThat(page.getByText(
                "E2Eテストユーザー1",
                new Page.GetByTextOptions().setExact(true)
        )).isVisible();

        assertThat(page.getByText(
                "E2Eテストユーザー10",
                new Page.GetByTextOptions().setExact(true)
        )).isVisible();

        assertThat(page.getByText(
                "E2Eテストユーザー11",
                new Page.GetByTextOptions().setExact(true)
        )).isVisible();

        assertThat(page.getByText(
                "E2Eテストユーザー12",
                new Page.GetByTextOptions().setExact(true)
        )).isVisible();
    }

    /**
     * ページネーション
     */
    @Test
    void userListPaginationTest() {
        createAdminAndUsers(12);

        openUserList();

        // テストユーザーだけに絞り込む
        page.locator("#name").fill("E2Eテストユーザー");
        page.locator("#searchButton").click();

        assertThat(page.locator("tbody tr")).hasCount(10);

        // 次ページ
        page.getByRole(
                com.microsoft.playwright.options.AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Go to next page")
        ).click();

        page.waitForURL(url ->
            url.contains("/admin/user/list")
                && url.contains("page=2")
                && url.contains("name=E2E")
        );

        assertThat(page.locator("tbody tr")).hasCount(3);
        assertThat(page.locator("a[aria-current='page']")).hasText("2");

        // 検索条件が引き継がれている
        assertThat(page.locator("#name")).hasValue("E2Eテストユーザー");

        // 前ページ
        page.getByRole(
                com.microsoft.playwright.options.AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Go to previous page")
        ).click();

        page.waitForURL(url ->
            url.contains("/admin/user/list")
                && url.contains("page=1")
                && url.contains("name=E2E")
        );

        assertThat(page.locator("tbody tr")).hasCount(10);
    }

    /**
     * 行クリックで編集画面へ遷移
     */
    @Test
    void userEditNavigationTest() {
        createAdminAndUsers(1);

        openUserList();

        Locator userRow = page.locator("tbody tr")
                .filter(new Locator.FilterOptions().setHasText("E2Eテストユーザー1"));

        userRow.click();

        page.waitForURL("**/admin/user/edit?id=*");

        assertThat(page).hasURL(
                java.util.regex.Pattern.compile(".*/admin/user/edit\\?id=\\d+")
        );
    }

    /**
     * 新規作成画面へ遷移
     */
    @Test
    void userNewNavigationTest() {
        createAdminAndUsers(1);

        openUserList();

        page.locator("#newButton").click();

        page.waitForURL(BASE_URL + "/admin/user/new");

        assertThat(page).hasURL(BASE_URL + "/admin/user/new");
    }

    /**
     * 削除モーダルをキャンセル
     */
    @Test
    void userDeleteCancelTest() {
        createAdminAndUsers(1);

        openUserList();

        Locator userRow = page.locator("tbody tr")
                .filter(new Locator.FilterOptions().setHasText("E2Eテストユーザー1"));

        Locator deleteButton = userRow.getByRole(
                com.microsoft.playwright.options.AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("ユーザーを削除")
        );

        String userId = deleteButton.getAttribute("data-user-id");

        deleteButton.click();

        Locator modal = page.locator("#deleteModal");

        assertThat(modal).isVisible();
        assertThat(page.locator("#deleteUserId")).hasValue(userId);

        // キャンセル
        page.locator("#deleteModalClose").click();

        assertThat(modal).not().isVisible();

        // ユーザーは削除されていない
        assertThat(userRow).isVisible();
    }

    /**
     * 削除実行
     */
    @Test
    void userDeleteTest() {
        createAdminAndUsers(1);

        openUserList();

        Locator userRow = page.locator("tbody tr")
                .filter(new Locator.FilterOptions().setHasText("E2Eテストユーザー1"));

        userRow.getByRole(
                com.microsoft.playwright.options.AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("ユーザーを削除")
        ).click();

        assertThat(page.locator("#deleteModal")).isVisible();

        // 削除実行
        page.locator("#deleteModal button[type='submit']").click();

        page.waitForURL(BASE_URL + "/admin/user/list");

        // 一覧から対象ユーザーが消えている
        assertThat(
                page.getByText(
                        "E2Eテストユーザー1",
                        new Page.GetByTextOptions().setExact(true)
                )
        ).hasCount(0);
    }

    /**
     * 管理者と一般ユーザーを作成する
     */
    private void createAdminAndUsers(int count) {
        testDataHelper.cleanup();
        testDataHelper.createAdminUserWithoutCleanup();
        testDataHelper.createUsersWithoutCleanup(count);
    }

    /**
     * 管理者でログインしてユーザー一覧を開く
     */
    private void openUserList() {
        login(testDataHelper.getEmail(), testDataHelper.getPassword());
        page.navigate(BASE_URL + "/admin/user/list");
    }
}