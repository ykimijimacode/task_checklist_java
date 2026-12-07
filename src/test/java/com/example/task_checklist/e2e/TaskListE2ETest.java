package com.example.task_checklist.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.FilePayload;

class TaskListE2ETest extends E2EBaseTest {

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @AfterEach
    void cleanupTestData() {
        testDataHelper.cleanup();
    }

    /**
     * タスク一覧画面の表示
     */
    @Test
    void taskListDisplayTest() {
        createUser();

        String incompleteTitle = "E2E未完了タスク";
        String completedTitle = "E2E完了タスク";

        LocalDate taskDate = testDataHelper.getToday();

        testDataHelper.createTask(
                incompleteTitle,
                taskDate,
                java.time.LocalTime.of(10, 0),
                java.time.LocalTime.of(10, 30)
        );

        testDataHelper.createTask(
                completedTitle,
                taskDate,
                java.time.LocalTime.of(13, 0),
                java.time.LocalTime.of(14, 0),
                true
        );

        openTaskList();

        // 画面・検索項目の表示確認
        assertThat(page.getByText("タスク一覧")).isVisible();
        assertThat(page.locator("#title")).isVisible();
        assertThat(page.locator("#date_from")).isVisible();
        assertThat(page.locator("#date_to")).isVisible();
        assertThat(page.locator("#completed")).isVisible();
        assertThat(page.locator("#searchButton")).isVisible();

        Locator incompleteRow = page.locator("tr:has-text('" + incompleteTitle + "')");
        Locator completedRow = page.locator("tr:has-text('" + completedTitle + "')");

        assertThat(incompleteRow).hasCount(1);
        assertThat(completedRow).hasCount(1);
        assertThat(completedRow.locator(".task-complete-switch"))
                .hasAttribute("aria-checked", "true");

        // 一覧を再読み込みして表示内容を確認
        page.reload();

        incompleteRow = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(incompleteTitle));

        completedRow = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(completedTitle));

        assertThat(incompleteRow).hasCount(1);
        assertThat(completedRow).hasCount(1);

        // 未完了タスクの表示内容
        assertThat(incompleteRow.locator("td").nth(0)).hasText(incompleteTitle);
        assertThat(incompleteRow.locator("td").nth(1)).hasText(taskDate.toString());
        assertThat(incompleteRow.locator("td").nth(2)).hasText("10:00");
        assertThat(incompleteRow.locator("td").nth(3)).hasText("10:30");

        assertThat(incompleteRow.locator(".task-complete-switch"))
                .hasAttribute("aria-checked", "false");
        assertThat(incompleteRow.locator(".task-complete-icon img"))
                .hasAttribute("src", "/images/cross.svg");

        // 完了タスクの表示内容
        assertThat(completedRow.locator("td").nth(0)).hasText(completedTitle);
        assertThat(completedRow.locator("td").nth(1)).hasText(taskDate.toString());
        assertThat(completedRow.locator("td").nth(2)).hasText("13:00");
        assertThat(completedRow.locator("td").nth(3)).hasText("14:00");

        assertThat(completedRow.locator(".task-complete-switch"))
                .hasAttribute("aria-checked", "true");
        assertThat(completedRow.locator(".task-complete-icon img"))
                .hasAttribute("src", "/images/check.svg");
    }

    @Test
    void searchTaskByTitleTest() {
        createUser();

        LocalDate taskDate = testDataHelper.getToday();

        testDataHelper.createTask(
                "E2E検索対象タスクA",
                taskDate,
                LocalTime.of(10, 0),
                LocalTime.of(10, 30)
        );

        testDataHelper.createTask(
                "E2E検索対象タスクB",
                taskDate,
                LocalTime.of(11, 0),
                LocalTime.of(11, 30)
        );

        testDataHelper.createTask(
                "E2E別タイトルタスク",
                taskDate,
                LocalTime.of(13, 0),
                LocalTime.of(13, 30)
        );

        openTaskList();

        page.locator("#title").fill("E2E検索対象");
        page.locator("#searchButton").click();

        Locator taskRows = page.locator(".taskRow");

        assertThat(taskRows).hasCount(2);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E検索対象タスクA")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E検索対象タスクB")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E別タイトルタスク")
        )).hasCount(0);

        assertThat(page.locator("#title")).hasValue("E2E検索対象");
    }

    @Test
    void searchTaskByDateRangeTest() {
        createUser();

        LocalDate today = testDataHelper.getToday();

        testDataHelper.createTask(
                "E2E範囲外タスク（開始前）",
                today.minusDays(3),
                LocalTime.of(9, 0),
                LocalTime.of(9, 30)
        );

        testDataHelper.createTask(
                "E2E開始日タスク",
                today.minusDays(2),
                LocalTime.of(10, 0),
                LocalTime.of(10, 30)
        );

        testDataHelper.createTask(
                "E2E範囲内タスク",
                today,
                LocalTime.of(11, 0),
                LocalTime.of(11, 30)
        );

        testDataHelper.createTask(
                "E2E終了日タスク",
                today.plusDays(2),
                LocalTime.of(13, 0),
                LocalTime.of(13, 30)
        );

        testDataHelper.createTask(
                "E2E範囲外タスク（終了後）",
                today.plusDays(3),
                LocalTime.of(14, 0),
                LocalTime.of(14, 30)
        );

        openTaskList();

        page.locator("#date_from").fill(today.minusDays(2).toString());
        page.locator("#date_to").fill(today.plusDays(2).toString());
        page.locator("#searchButton").click();

        Locator taskRows = page.locator(".taskRow");

        assertThat(taskRows).hasCount(3);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E開始日タスク")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E範囲内タスク")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E終了日タスク")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E範囲外タスク")
        )).hasCount(0);

        assertThat(page.locator("#date_from"))
                .hasValue(today.minusDays(2).toString());

        assertThat(page.locator("#date_to"))
                .hasValue(today.plusDays(2).toString());
    }

    @Test
    void searchTaskByCompletedTest() {
        createUser();

        LocalDate today = testDataHelper.getToday();

        testDataHelper.createTask(
                "E2E完了タスクA",
                today,
                LocalTime.of(9, 0),
                LocalTime.of(9, 30),
                true
        );

        testDataHelper.createTask(
                "E2E完了タスクB",
                today,
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                true
        );

        testDataHelper.createTask(
                "E2E未完了タスク",
                today,
                LocalTime.of(11, 0),
                LocalTime.of(11, 30)
        );

        openTaskList();

        // 2件を完了状態に変更
        Locator completedRowA = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText("E2E完了タスクA"));

        Locator completedRowB = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText("E2E完了タスクB"));

        assertThat(completedRowA.locator(".task-complete-switch"))
                .hasAttribute("aria-checked", "true");

        assertThat(completedRowB.locator(".task-complete-switch"))
                .hasAttribute("aria-checked", "true");

        // 完了タスクを検索
        page.locator("#completed").selectOption("true");
        page.locator("#searchButton").click();

        Locator taskRows = page.locator(".taskRow");

        assertThat(taskRows).hasCount(2);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E完了タスクA")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E完了タスクB")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E未完了タスク")
        )).hasCount(0);

        assertThat(page.locator("#completed")).hasValue("true");

        // 未完了タスクを検索
        page.locator("#completed").selectOption("false");
        page.locator("#searchButton").click();

        taskRows = page.locator(".taskRow");

        assertThat(taskRows).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E未完了タスク")
        )).hasCount(1);

        assertThat(taskRows.filter(
                new Locator.FilterOptions().setHasText("E2E完了タスク")
        )).hasCount(0);

        assertThat(page.locator("#completed")).hasValue("false");
    }

    @Test
    void toggleTaskCompletedTest() {
        createUser();

        String title = "E2E未完了から完了テスト";

        testDataHelper.createTask(
                title,
                testDataHelper.getToday(),
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                false
        );

        openTaskList();

        Locator taskRow = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(title));

        Locator completeSwitch = taskRow.locator(".task-complete-switch");
        Locator completeIcon = taskRow.locator(".task-complete-icon img");

        // 初期状態：未完了
        assertThat(taskRow).hasCount(1);
        assertThat(completeSwitch).hasAttribute("aria-checked", "false");
        assertThat(completeIcon).hasAttribute(
                "src", Pattern.compile(".*/images/cross\\.svg")
        );

        // 完了に切り替え
        Response response = page.waitForResponse(
                r -> r.url().endsWith("/complete"),
                () -> completeSwitch.click()
        );

        assertEquals(response.status(), 200);

        // 切り替え後：完了
        assertThat(completeSwitch).hasAttribute("aria-checked", "true");
        assertThat(completeIcon).hasAttribute(
                "src", Pattern.compile(".*/images/check\\.svg")
        );

        // 再読み込み後も完了状態が維持される
        page.reload();

        taskRow = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(title));

        assertThat(taskRow.locator(".task-complete-switch"))
                .hasAttribute("aria-checked", "true");

        assertThat(taskRow.locator(".task-complete-icon img"))
                .hasAttribute("src", Pattern.compile(".*/images/check\\.svg"));
    }

    @Test
    void toggleTaskUncompletedTest() {
        createUser();

        String title = "E2E完了から未完了テスト";

        testDataHelper.createTask(
                title,
                testDataHelper.getToday(),
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                true
        );

        openTaskList();

        Locator taskRow = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(title));

        Locator completeSwitch = taskRow.locator(".task-complete-switch");
        Locator completeIcon = taskRow.locator(".task-complete-icon img");

        // 初期状態：完了
        assertThat(taskRow).hasCount(1);
        assertThat(completeSwitch).hasAttribute("aria-checked", "true");
        assertThat(completeIcon).hasAttribute(
                "src", Pattern.compile(".*/images/check\\.svg")
        );

        // 未完了に切り替え
        Response response = page.waitForResponse(
                r -> r.url().endsWith("/complete"),
                () -> completeSwitch.click()
        );

        assertEquals(response.status(), 200);

        // 切り替え後：未完了
        assertThat(completeSwitch).hasAttribute("aria-checked", "false");
        assertThat(completeIcon).hasAttribute(
                "src", Pattern.compile(".*/images/cross\\.svg")
        );

        // 再読み込み後も未完了状態が維持される
        page.reload();

        taskRow = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(title));

        assertThat(taskRow.locator(".task-complete-switch"))
                .hasAttribute("aria-checked", "false");

        assertThat(taskRow.locator(".task-complete-icon img"))
                .hasAttribute("src", Pattern.compile(".*/images/cross\\.svg"));
    }

    @Test
    void openTaskDetailTest() {
        createUser();

        String title = "E2E詳細表示テスト";
        LocalDate taskDate = testDataHelper.getToday();

        testDataHelper.createTask(
                title,
                taskDate,
                LocalTime.of(10, 0),
                LocalTime.of(10, 30)
        );

        openTaskList();

        Locator taskRow = page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(title));

        // タスク行をクリック
        taskRow.click();

        Locator modal = page.locator("#taskDetailModal");

        // モーダル表示
        assertThat(modal).isVisible();
        assertThat(page.locator("#taskDetailOverlay")).isVisible();

        // タスク詳細
        assertThat(page.locator("#detailTitle")).hasText(title);
        assertThat(page.locator("#detailDate")).hasText(
                taskDate.getYear() + "年"
                    + taskDate.getMonthValue() + "月"
                    + taskDate.getDayOfMonth() + "日"
            );
        assertThat(page.locator("#detailTime")).hasText("10:00～10:30");
        assertThat(page.locator("#detailBody")).hasText("");

        // メモ
        assertThat(page.locator("#memoTabs")).isVisible();
        assertThat(page.locator("#memoBody")).isVisible();
        assertThat(page.locator("#memoBody")).hasValue("");

        // メモがない場合は最初のメモが自動追加される
        assertThat(page.locator("#memoTabs button")).hasCount(2);
        assertThat(page.locator("#memoTabs button").nth(0)).hasText("1");
        assertThat(page.locator("#memoTabs button").nth(1)).hasText("+");

        // 添付ファイル
        assertThat(page.locator("#attachFileInput")).isVisible();
        assertThat(page.locator("#attachList li")).hasCount(0);

        // 閉じるボタン
        assertThat(page.locator("#closeButton")).isVisible();
    }

    @Test
    void closeTaskDetailTest() {
        createUser();

        String title = "E2E詳細閉じるテスト";

        testDataHelper.createTask(
                title,
                testDataHelper.getToday(),
                LocalTime.of(10, 0),
                LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
                .filter(new Locator.FilterOptions().setHasText(title))
                .click();
        page.waitForTimeout(100);

        Locator modal = page.locator("#taskDetailModal");
        Locator overlay = page.locator("#taskDetailOverlay");

        assertThat(modal).isVisible();
        assertThat(overlay).isVisible();

        page.locator("#closeButton").click();

        assertThat(modal).isHidden();
        assertThat(overlay).isHidden();
    }

    @Test
    void saveMemoTest() {
        createUser();

        String title = "E2Eメモ登録テスト";
        String memo = "E2Eメモの登録確認";

        testDataHelper.createTask(
            title,
            testDataHelper.getToday(),
            LocalTime.of(10, 0),
            LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        Locator memoBody = page.locator("#memoBody");

        assertThat(memoBody).isVisible();

        memoBody.fill(memo);

        page.onceDialog(dialog -> {
            assertEquals("alert", dialog.type());
            assertEquals("メモを保存しました", dialog.message());
            dialog.accept();
        });

        page.locator("#memoSaveButton").click();

        // モーダルを閉じて、再度開く
        page.locator("#closeButton").click();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        assertThat(page.locator("#memoBody")).hasValue(memo);
    }

    @Test
    void addAndSwitchMemoTest() {
        createUser();

        String title = "E2Eメモ切り替えテスト";
        String memo1 = "1件目のメモ";
        String memo2 = "2件目のメモ";

        testDataHelper.createTask(
            title,
            testDataHelper.getToday(),
            LocalTime.of(10, 0),
            LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        Locator tabs = page.locator("#memoTabs button");
        Locator memoBody = page.locator("#memoBody");

        // 1件目を入力
        memoBody.fill(memo1);
        // ＋ボタンで2件目を追加
        tabs.nth(1).click();

        assertThat(memoBody).hasValue("");

        memoBody.fill(memo2);

        // 1件目に切り替え
        tabs.nth(0).click();
        assertThat(memoBody).hasValue(memo1);

        // 2件目に切り替え
        tabs.nth(1).click();
        assertThat(memoBody).hasValue(memo2);

        // 保存
        page.onceDialog(dialog -> {
            assertEquals("alert", dialog.type());
            assertEquals("メモを保存しました", dialog.message());
            dialog.accept();
        });

        page.locator("#memoSaveButton").click();

        // 再表示して保存内容を確認
        page.locator("#closeButton").click();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();

        page.waitForTimeout(100);

        tabs = page.locator("#memoTabs button");

        assertThat(tabs).hasCount(3);
        assertThat(tabs.nth(0)).hasText("1");
        assertThat(tabs.nth(1)).hasText("2");
        assertThat(tabs.nth(2)).hasText("+");

        tabs.nth(0).click();
        assertThat(memoBody).hasValue(memo1);

        tabs.nth(1).click();
        assertThat(memoBody).hasValue(memo2);
    }

    @Test
    void memoLimitTest() {
        createUser();

        String title = "E2Eメモ最大件数テスト";

        testDataHelper.createTask(
            title,
            testDataHelper.getToday(),
            LocalTime.of(10, 0),
            LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        Locator tabs = page.locator("#memoTabs button");
        Locator memoBody = page.locator("#memoBody");

        for (int i = 1; i <= 4; i++) {
            memoBody.fill("メモ" + i);

            if (i < 4) {
                tabs.last().click();
            }
        }

        // 4件になったら＋ボタンはなくなる
        assertThat(tabs).hasCount(4);

        for (int i = 0; i < 4; i++) {
            assertThat(tabs.nth(i)).hasText(String.valueOf(i + 1));
        }

        page.onceDialog(dialog -> {
            assertEquals("alert", dialog.type());
            dialog.accept();
        });

        page.locator("#memoSaveButton").click();

        // 再表示後も4件あることを確認
        page.locator("#closeButton").click();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        assertThat(page.locator("#memoTabs button")).hasCount(4);
    }

    @Test
    void uploadAndDownloadAttachTest() {
        createUser();

        String title = "E2E添付アップロードテスト";
        String filename = "e2e-attach.txt";

        testDataHelper.createTask(
            title,
            testDataHelper.getToday(),
            LocalTime.of(10, 0),
            LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        // アップロード
        uploadTestFile(filename);

        assertThat(page.locator("#attachList li")).hasCount(1);
        assertThat(page.locator("#attachList li")).hasText(filename + "⬇");

        // モーダルを閉じて再表示
        page.locator("#closeButton").click();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        assertThat(page.locator("#attachList li")).hasCount(1);
        assertThat(page.locator("#attachList li")).hasText(filename + "⬇");

        // ダウンロード
        Download download = page.waitForDownload(
            () -> page.locator("#attachList a").click()
        );

        assertEquals(filename, download.suggestedFilename());
    }

    @Test
    void deleteAttachTest() {
        createUser();

        String title = "E2E添付削除テスト";
        String filename = "delete-test.txt";

        testDataHelper.createTask(
            title,
            testDataHelper.getToday(),
            LocalTime.of(10, 0),
            LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        uploadTestFile(filename);

        assertThat(page.locator("#attachList li")).hasCount(1);

        // 削除確認ダイアログを承認
        Response response = page.waitForResponse(
            res -> res.url().contains("/attaches/")
                && "DELETE".equals(res.request().method()),
            () -> {
                page.onceDialog(dialog -> {
                    assertEquals("confirm", dialog.type());
                    assertEquals(
                        "この添付ファイルを削除しますか？",
                        dialog.message()
                    );
                    dialog.accept();
                });

                page.locator("#attachList li button").click();
            }
        );

        assertEquals(204, response.status());

        assertThat(page.locator("#attachList li")).hasCount(0);
    }

    @Test
    void attachFileCountLimitTest() {
        createUser();

        String title = "E2E添付最大件数テスト";

        testDataHelper.createTask(
            title,
            testDataHelper.getToday(),
            LocalTime.of(10, 0),
            LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        // 5件登録
        for (int i = 1; i <= 5; i++) {
            uploadTestFile("test-" + i + ".txt");
        }

        assertThat(page.locator("#attachList li")).hasCount(5);

        // 6件目は拒否される
        page.onceDialog(dialog -> {
            assertEquals("alert", dialog.type());
            dialog.accept();
        });

        Response response = page.waitForResponse(
            res -> res.url().contains("/attaches")
                && "POST".equals(res.request().method()),
            () -> page.locator("#attachFileInput").setInputFiles(
                new FilePayload(
                    "test-6.txt",
                    "text/plain",
                    "6件目のファイル".getBytes(StandardCharsets.UTF_8)
                )
            )
        );

        assertEquals(422, response.status());

        // 登録済みの5件は維持される
        assertThat(page.locator("#attachList li")).hasCount(5);
    }

    @Test
    void attachFileSizeLimitTest() {
        createUser();

        String title = "E2E添付サイズ制限テスト";

        testDataHelper.createTask(
            title,
            testDataHelper.getToday(),
            LocalTime.of(10, 0),
            LocalTime.of(10, 30)
        );

        openTaskList();

        page.locator(".taskRow")
            .filter(new Locator.FilterOptions().setHasText(title))
            .click();
        page.waitForTimeout(100);

        byte[] content = new byte[10 * 1024 * 1024 + 1];

        page.onceDialog(dialog -> {
            assertEquals("alert", dialog.type());
            dialog.accept();
        });

        Response response = page.waitForResponse(
            res -> res.url().contains("/attaches")
                && "POST".equals(res.request().method()),
            () -> page.locator("#attachFileInput").setInputFiles(
                new FilePayload(
                    "over-size.txt",
                    "application/octet-stream",
                    content
                )
            )
        );
        page.waitForTimeout(1000);
        assertEquals(422, response.status());

        assertThat(page.locator("#attachList li")).hasCount(0);
    }

    @Test
    void taskListUnauthenticatedTest() {
        page.navigate(BASE_URL + "/user/task/list");

        page.waitForURL("**/login");

        assertThat(page).hasURL(BASE_URL + "/login");
    }

    /**
     * テスト用ユーザーを作成する
     */
    private void createUser() {
        testDataHelper.createUser();
    }

    /**
     * ログインしてタスク一覧画面を開く
     */
    private void openTaskList() {
        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/task/list");
    }

    private void uploadTestFile(String filename) {
        FilePayload file = new FilePayload(
            filename,
            "text/plain",
            "E2E添付ファイルテスト".getBytes(StandardCharsets.UTF_8)
        );

        Response response = page.waitForResponse(
            res -> res.url().contains("/attaches")
                && "POST".equals(res.request().method()),
            () -> page.locator("#attachFileInput").setInputFiles(file)
        );

        assertEquals(201, response.status());
    }
}