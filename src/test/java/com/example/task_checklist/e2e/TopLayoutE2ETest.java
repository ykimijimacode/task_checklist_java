
package com.example.task_checklist.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;


class TopLayoutE2ETest extends E2EBaseTest {

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @AfterEach
    void cleanupTestData() {
        testDataHelper.cleanup();
    }

    // 一般ユーザー：ヘッダーとサイドバーの表示
    @Test
    void userLayoutDisplayTest() {
        testDataHelper.createUser();

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        // ヘッダー
        assertThat(page.getByText("REMINDER")).isVisible();
        assertThat(page.getByText("E2Eテストユーザー")).isVisible();

        // サイドバー
        assertThat(page.getByText("タスク登録")).isVisible();
        assertThat(page.getByText("タスク管理")).isVisible();
        assertThat(page.getByText("リマインド履歴")).isVisible();
        assertThat(page.getByText("アカウント管理")).isVisible();

        // 管理者メニューは表示されない
        assertThat(page.getByText("ユーザー管理")).hasCount(0);

        // ログアウト
        assertThat(page.getByText("ログアウト")).isVisible();
    }

    // 一般ユーザー：各メニューの遷移
    @Test
    void userMenuNavigationTest() {
        testDataHelper.createUser();

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        // タスク登録
        page.getByText("タスク登録").click();
        page.waitForURL(BASE_URL + "/user/task/calendar");
        assertThat(page).hasURL(BASE_URL + "/user/task/calendar");

        // タスク管理
        page.navigate(BASE_URL + "/dashboard");
        page.getByText("タスク管理").click();
        page.waitForURL(BASE_URL + "/user/task/list");
        assertThat(page).hasURL(BASE_URL + "/user/task/list");

        // リマインド履歴
        page.navigate(BASE_URL + "/dashboard");
        page.getByText("リマインド履歴").click();
        page.waitForURL(BASE_URL + "/user/remind-history/list");
        assertThat(page).hasURL(BASE_URL + "/user/remind-history/list");

        // アカウント管理
        page.navigate(BASE_URL + "/dashboard");
        page.getByText("アカウント管理").click();
        page.waitForURL(BASE_URL + "/user/account");
        assertThat(page).hasURL(BASE_URL + "/user/account");
    }

    // 管理者：管理者メニューの表示
    @Test
    void adminMenuDisplayTest() {
        testDataHelper.createAdminUser();

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        assertThat(page.getByText("ユーザー管理")).isVisible();
    }

    // 管理者：ユーザー管理画面への遷移
    @Test
    void adminMenuNavigationTest() {
        testDataHelper.createAdminUser();

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.getByText("ユーザー管理").click();

        page.waitForURL(BASE_URL + "/admin/user/list");
        assertThat(page).hasURL(BASE_URL + "/admin/user/list");
    }

    // ログアウト
    @Test
    void logoutTest() {
        testDataHelper.createUser();

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.getByText("ログアウト").click();

        // ログイン画面へ遷移
        page.waitForURL("**/login**");
        assertThat(page).hasURL(
                java.util.regex.Pattern.compile(".*/login(?:\\?.*)?")
        );

        // ログアウト後はダッシュボードにアクセスできない
        page.navigate(BASE_URL + "/dashboard");
        page.waitForURL("**/login**");
        assertThat(page).hasURL(
                java.util.regex.Pattern.compile(".*/login(?:\\?.*)?")
        );
    }
}
