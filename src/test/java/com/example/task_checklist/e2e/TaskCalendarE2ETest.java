
package com.example.task_checklist.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

class TaskCalendarE2ETest extends E2EBaseTest {

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @AfterEach
    void cleanupTestData() {
        testDataHelper.cleanup();
    }

    /**
     * カレンダー画面の表示
     */
    @Test
    void calendarDisplayTest() {
        createUser();

        openCalendar();

        // 見出し
        assertThat(page.getByText("タスクカレンダー")).isVisible();

        // FullCalendar
        assertThat(page.locator("#calendar")).isVisible();
        assertThat(page.locator(".fc-toolbar")).isVisible();
        assertThat(page.locator(".fc-toolbar-title")).isVisible();

        // 表示切り替えボタン
        assertThat(page.locator(".fc-dayGridMonth-button")).isVisible();
        assertThat(page.locator(".fc-timeGridWeek-button")).isVisible();
        assertThat(page.locator(".fc-timeGridDay-button")).isVisible();

        // 前月・次月・今日
        assertThat(page.locator(".fc-prev-button")).isVisible();
        assertThat(page.locator(".fc-next-button")).isVisible();
        assertThat(page.locator(".fc-today-button")).isVisible();
    }

    /**
     * 日付クリックで新規登録シートを表示
     */
    @Test
    void openTaskSheetByDateClickTest() {
        createUser();

        openCalendar();

        String today = testDataHelper.getToday().toString();

        // 今日の日付セルをクリック
        page.locator(".fc-daygrid-day[data-date='" + today + "']").click();

        Locator sheet = page.locator("#taskSheet");

        assertThat(sheet).isVisible();

        // シート内の入力欄
        assertThat(page.locator("#taskTitle")).isVisible();
        assertThat(page.locator("#taskBody")).isVisible();
        assertThat(page.locator("#taskStartTime")).isVisible();
        assertThat(page.locator("#taskDueTime")).isVisible();

        // 新規登録用の初期値
        assertThat(page.locator("#taskSheetTitle")).hasText("予定の登録");
        assertThat(page.locator("#taskDate")).hasValue(today);
        assertThat(page.locator("#startDate")).hasValue(today);

        // 削除ボタンは非表示
        assertThat(page.locator("#taskDeleteButton")).not().isVisible();

        // 保存ボタン
        assertThat(page.locator("#taskSaveButton")).isVisible();
    }

    /**
     * 閉じるボタンでシートを閉じる
     */
    @Test
    void closeTaskSheetByButtonTest() {
        createUser();

        openCalendar();

        String today = testDataHelper.getToday().toString();

        page.locator(".fc-daygrid-day[data-date='" + today + "']").click();

        Locator sheet = page.locator("#taskSheet");

        assertThat(sheet).isVisible();

        page.locator("#taskSheetClose").click();

        assertThat(sheet).not().isVisible();
    }

    /**
     * オーバーレイクリックでシートを閉じる
     */
    @Test
    void closeTaskSheetByOverlayTest() {
        createUser();

        openCalendar();

        String today = testDataHelper.getToday().toString();

        page.locator(".fc-daygrid-day[data-date='" + today + "']").click();

        Locator sheet = page.locator("#taskSheet");

        assertThat(sheet).isVisible();

        page.locator("#taskSheetOverlay").click(new Locator.ClickOptions().setPosition(10, 10));

        assertThat(sheet).not().isVisible();
    }

    /**
     * 通常タスクの新規登録
     */
    @Test
    void createSingleTaskTest() {
        createUser();

        openCalendar();

        String today = testDataHelper.getToday().toString();
        String taskTitle = "E2E新規登録タスク";

        // 今日の日付をクリックしてシートを開く
        page.locator(".fc-daygrid-day[data-date='" + today + "']").click();

        Locator sheet = page.locator("#taskSheet");

        assertThat(sheet).isVisible();

        // タスク情報を入力
        page.locator("#taskTitle").fill(taskTitle);
        page.locator("#taskBody").fill("E2E新規登録テスト本文");
        page.locator("#taskStartTime").fill("09:00");
        page.locator("#taskDueTime").fill("10:00");

        // 繰り返し設定なし
        assertThat(page.locator("#cycleType")).hasValue("");

        // 保存
        page.locator("#taskSaveButton").click();

        // シートが閉じる
        assertThat(sheet).not().isVisible();

        // カレンダーに登録したタスクが表示される
        Locator createdTask = page.locator(".fc-event").filter(new Locator.FilterOptions().setHasText(taskTitle));

        assertThat(createdTask).hasCount(1);
        assertThat(createdTask).isVisible();
    }

    /**
     * タイトル未入力
     */
    @Test
    void createTaskWithoutTitleTest() {
        createUser();

        openCalendar();

        openNewTaskSheet();

        page.locator("#taskStartTime").fill("09:00");
        page.locator("#taskDueTime").fill("10:00");

        page.locator("#taskSaveButton").click();

        assertThat(page.locator("#titleError")).isVisible();
        assertThat(page.locator("#titleError")).hasText("タイトルを入力してください");

        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * 開始・終了時刻未入力
     */
    @Test
    void createTaskWithoutTimeTest() {
        createUser();

        openCalendar();

        openNewTaskSheet();

        page.locator("#taskTitle").fill("E2E時刻未入力タスク");

        // 初期値をクリア
        page.locator("#taskStartTime").fill("");
        page.locator("#taskDueTime").fill("");

        page.locator("#taskSaveButton").click();

        assertThat(page.locator("#startTimeError")).isVisible();
        assertThat(page.locator("#startTimeError")).hasText("開始時刻を入力してください");
        assertThat(page.locator("#dueTimeError")).isVisible();
        assertThat(page.locator("#dueTimeError")).hasText("終了時刻を入力してください");

        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * 終了時刻が開始時刻より前
     */
    @Test
    void createTaskWithInvalidTimeTest() {
        createUser();

        openCalendar();

        openNewTaskSheet();

        page.locator("#taskTitle").fill("E2E時刻不正タスク");
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("09:00");

        page.locator("#taskSaveButton").click();

        assertThat(page.locator("#dueTimeError")).isVisible();
        assertThat(page.locator("#dueTimeError")).hasText("終了時刻は開始時刻以降にしてください");

        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * リマインド時間未選択
     */
    @Test
    void createTaskWithoutRemindMinutesTest() {
        createUser();

        openCalendar();

        openNewTaskSheet();

        page.locator("#taskTitle").fill("E2Eリマインド設定不正タスク");
        page.locator("#taskStartTime").fill("09:00");
        page.locator("#taskDueTime").fill("10:00");

        // リマインドを有効化
        page.locator("#taskRemindEnabled").check();

        // 時間は未選択
        assertThat(page.locator("#taskRemindMinutesBefore")).hasValue("");

        page.locator("#taskSaveButton").click();

        assertThat(page.locator("#remindMinutesBeforeError")).isVisible();
        assertThat(page.locator("#remindMinutesBeforeError")).hasText("時間前リマインドを選択してください");

        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * 既存タスクをクリックして編集シートを表示
     */
    @Test
    void openTaskSheetForEditTest() {
        createUser();

        String taskTitle = "E2E編集対象タスク";
        String today = testDataHelper.getToday().toString();

        testDataHelper.createTask(
                taskTitle,
                testDataHelper.getToday(),
                java.time.LocalTime.of(10, 0),
                java.time.LocalTime.of(10, 30)
        );

        openCalendar();

        // カレンダー上のイベントをクリック
        Locator taskEvent = page.locator(".fc-event")
                .filter(new Locator.FilterOptions().setHasText(taskTitle));

        assertThat(taskEvent).hasCount(1);

        taskEvent.click();

        Locator sheet = page.locator("#taskSheet");

        assertThat(sheet).isVisible();

        // 編集用の表示
        assertThat(page.locator("#taskSheetTitle")).hasText("予定の更新");

        // 登録済みの値がフォームに反映されている
        assertThat(page.locator("#taskTitle")).hasValue(taskTitle);
        assertThat(page.locator("#taskDate")).hasValue(today);
        assertThat(page.locator("#taskStartTime")).hasValue("10:00:00");
        assertThat(page.locator("#taskDueTime")).hasValue("10:30:00");

        // 今回のテストデータでは未設定
        assertThat(page.locator("#taskBody")).hasValue("");

        // 削除ボタンが表示される
        assertThat(page.locator("#taskDeleteButton")).isVisible();

        // 保存ボタンが表示される
        assertThat(page.locator("#taskSaveButton")).isVisible();
    }

    /**
     * 通常タスクの編集・更新
     */
    @Test
    void updateSingleTaskTest() {
        createUser();

        String oldTitle = "E2E編集前タスク";
        String newTitle = "E2E編集後タスク";
        String today = testDataHelper.getToday().toString();

        testDataHelper.createTask(
                oldTitle,
                testDataHelper.getToday(),
                java.time.LocalTime.of(10, 0),
                java.time.LocalTime.of(10, 30)
        );

        openCalendar();

        // 編集対象のイベントをクリック
        Locator taskEvent = page.locator(".fc-event")
                .filter(new Locator.FilterOptions().setHasText(oldTitle));

        assertThat(taskEvent).hasCount(1);

        taskEvent.click();

        assertThat(page.locator("#taskSheet")).isVisible();

        // 初期値の確認
        assertThat(page.locator("#taskTitle")).hasValue(oldTitle);
        assertThat(page.locator("#taskDate")).hasValue(today);
        assertThat(page.locator("#taskStartTime")).hasValue("10:00:00");
        assertThat(page.locator("#taskDueTime")).hasValue("10:30:00");

        // 内容を変更
        page.locator("#taskTitle").fill(newTitle);
        page.locator("#taskBody").fill("E2E編集後の本文");
        page.locator("#taskStartTime").fill("09:00");
        page.locator("#taskDueTime").fill("11:00");

        // 保存
        page.locator("#taskSaveButton").click();

        // シートが閉じる
        assertThat(page.locator("#taskSheet")).not().isVisible();

        // カレンダーに変更後のイベントが表示される
        Locator updatedTask = page.locator(".fc-event")
                .filter(new Locator.FilterOptions().setHasText(newTitle));

        assertThat(updatedTask).hasCount(1);
        assertThat(updatedTask).isVisible();

        // 変更前のタイトルは表示されない
        assertThat(
                page.locator(".fc-event")
                        .filter(new Locator.FilterOptions().setHasText(oldTitle))
        ).hasCount(0);
    }

    @Test
    void cancelDeleteTaskTest() {
        String title = "削除キャンセルテスト";

        testDataHelper.createUser();
        testDataHelper.createTask(
                title,
                testDataHelper.getToday(),
                java.time.LocalTime.of(10, 0),
                java.time.LocalTime.of(10, 30)
        );

        openCalendar();

        page.locator(".fc-event").filter(
                new Locator.FilterOptions().setHasText(title)
        ).click();

        page.locator("#taskDeleteButton").click();

        // 確認ダイアログでキャンセル
        // ※既存の確認ダイアログの実装に合わせて操作する

        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isVisible();
        PlaywrightAssertions.assertThat(
                page.locator(".fc-event").filter(
                        new Locator.FilterOptions().setHasText(title)
                )
        ).hasCount(1);
    }

    @Test
    void deleteTaskTest() {
        String title = "タスク削除テスト";

        testDataHelper.createUser();
        testDataHelper.createTask(
                title,
                testDataHelper.getToday(),
                java.time.LocalTime.of(10, 0),
                java.time.LocalTime.of(10, 30)
        );

        openCalendar();

        page.locator(".fc-event").filter(
                new Locator.FilterOptions().setHasText(title)
        ).click();

        page.locator("#taskDeleteButton").click();

        // 確認ダイアログで削除を確定
        // ※既存の確認ダイアログの実装に合わせて操作する

        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isHidden();
        PlaywrightAssertions.assertThat(
                page.locator(".fc-event").filter(
                        new Locator.FilterOptions().setHasText(title)
                )
        ).hasCount(0);
    }

    @Test
    void createDailyScheduleTest() {
        String title = "毎日繰り返しテスト";

        LocalDate today = testDataHelper.getToday();
        LocalDate endDate = today.plusDays(3);

        testDataHelper.createUser();
        openCalendar();

        page.locator(".fc-daygrid-day[data-date='" + today + "']").click();

        page.locator("#taskTitle").fill(title);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");

        page.locator("#cycleType").selectOption("daily");
        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        // 登録後の確認
        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isHidden();

        for (int i = 0; i <= 3; i++) {
            String date = today.plusDays(i).toString();

            PlaywrightAssertions.assertThat(
                    page.locator(".fc-daygrid-day[data-date='" + date + "']")
                            .locator(".fc-event")
                            .filter(new Locator.FilterOptions().setHasText(title))
            ).hasCount(1);
        }
    }

    @Test
    void createWeeklyScheduleTest() {
        String title = "曜日指定繰り返しテスト";

        LocalDate startDate = LocalDate.of(2026, 11, 15);
        LocalDate endDate = startDate.plusDays(14);

        testDataHelper.createUser();
        openCalendar();

        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(title);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");

        page.locator("#cycleType").selectOption("weekly");

        // 月曜日・水曜日を選択
        page.locator("input[name='cycleValue'][value='1']").check();
        page.locator("input[name='cycleValue'][value='3']").check();

        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isHidden();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            boolean expected = date.getDayOfWeek() == DayOfWeek.MONDAY
                    || date.getDayOfWeek() == DayOfWeek.WEDNESDAY;

            Locator event = page.locator(
                    ".fc-daygrid-day[data-date='" + date + "'] .fc-event"
            ).filter(new Locator.FilterOptions().setHasText(title));

            if (expected) {
                PlaywrightAssertions.assertThat(event).hasCount(1);
            } else {
                PlaywrightAssertions.assertThat(event).hasCount(0);
            }
        }
    }

    @Test
    void updateSingleTaskInScheduleTest() {
        String oldTitle = "繰り返し編集前";
        String newTitle = "繰り返し編集後";

        LocalDate startDate = LocalDate.of(2026, 11, 15);
        LocalDate endDate = LocalDate.of(2026, 11, 29);
        LocalDate targetDate = LocalDate.of(2026, 11, 16);
        LocalDate otherDate = LocalDate.of(2026, 11, 18);

        testDataHelper.createUser();
        openCalendar();

        // 2026年11月を表示
        // ※既存の月移動処理を使用

        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(oldTitle);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");
        page.locator("#cycleType").selectOption("daily");
        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        // 対象日のタスクを開く
        page.locator(".fc-daygrid-day[data-date='" + targetDate + "'] .fc-event")
                .filter(new Locator.FilterOptions().setHasText(oldTitle))
                .click();

        PlaywrightAssertions.assertThat(page.locator("#taskTitle"))
                .hasValue(oldTitle);
        PlaywrightAssertions.assertThat(page.locator("#taskStartTime"))
                .hasValue("10:00:00");
        PlaywrightAssertions.assertThat(page.locator("#taskDueTime"))
                .hasValue("10:30:00");

        // タスク1件だけ編集
        page.locator("#taskTitle").fill(newTitle);
        page.locator("#taskSaveButton").click();
        page.locator("#updateSingleButton").click();

        // 対象日のみ変更されること
        PlaywrightAssertions.assertThat(
                page.locator(".fc-daygrid-day[data-date='" + targetDate + "'] .fc-event")
                        .filter(new Locator.FilterOptions().setHasText(newTitle))
        ).hasCount(1);

        PlaywrightAssertions.assertThat(
                page.locator(".fc-daygrid-day[data-date='" + otherDate + "'] .fc-event")
                        .filter(new Locator.FilterOptions().setHasText(oldTitle))
        ).hasCount(1);
    }

    @Test
    void updateEntireScheduleTest() {
        String oldTitle = "スケジュール全体編集前";
        String newTitle = "スケジュール全体編集後";

        LocalDate startDate = LocalDate.of(2026, 11, 15);
        LocalDate endDate = LocalDate.of(2026, 11, 29);

        testDataHelper.createUser();
        openCalendar();

        // 2026年11月を表示
        // ※既存の月移動処理を使用

        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(oldTitle);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");
        page.locator("#cycleType").selectOption("daily");
        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        // 期間中の予定を開く
        page.locator(".fc-daygrid-day[data-date='2026-11-16'] .fc-event")
                .filter(new Locator.FilterOptions().setHasText(oldTitle))
                .click();

        // 初期値確認
        PlaywrightAssertions.assertThat(page.locator("#taskTitle"))
                .hasValue(oldTitle);
        PlaywrightAssertions.assertThat(page.locator("#taskStartTime"))
                .hasValue("10:00:00");
        PlaywrightAssertions.assertThat(page.locator("#taskDueTime"))
                .hasValue("10:30:00");

        // タイトル・時刻を変更
        page.locator("#taskTitle").fill(newTitle);
        page.locator("#taskStartTime").fill("11:00");
        page.locator("#taskDueTime").fill("11:30");

        page.locator("#taskSaveButton").click();

        // スケジュール全体を更新
        page.locator("#updateScheduleButton").click();

        // 変更後の予定が表示されること
        for (LocalDate date = startDate;
                !date.isAfter(endDate);
                date = date.plusDays(1)) {

            Locator event = page.locator(
                    ".fc-daygrid-day[data-date='" + date + "'] .fc-event"
            ).filter(new Locator.FilterOptions().setHasText(newTitle));

            PlaywrightAssertions.assertThat(event).hasCount(1);
        }

        // 旧タイトルが残っていないこと
        PlaywrightAssertions.assertThat(
                page.locator(".fc-event").filter(
                        new Locator.FilterOptions().setHasText(oldTitle)
                )
        ).hasCount(0);
    }

    @Test
    void deleteEntireScheduleTest() {
        String title = "スケジュール全体削除テスト";

        LocalDate startDate = LocalDate.of(2026, 11, 15);
        LocalDate endDate = LocalDate.of(2026, 11, 29);
        LocalDate targetDate = LocalDate.of(2026, 11, 16);

        testDataHelper.createUser();
        openCalendar();

        // 毎日繰り返しの予定を登録
        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(title);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");
        page.locator("#cycleType").selectOption("daily");
        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isHidden();

        // 登録された予定を開く
        page.locator(".fc-daygrid-day[data-date='" + targetDate + "'] .fc-event")
                .filter(new Locator.FilterOptions().setHasText(title))
                .click();

        // 削除ボタン
        page.locator("#taskDeleteButton").click();
        page.locator("#updateScheduleButton").click();

        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isHidden();

        // 期間内の予定がすべて削除されたこと
        for (LocalDate date = startDate;
                !date.isAfter(endDate);
                date = date.plusDays(1)) {

            Locator event = page.locator(
                    ".fc-daygrid-day[data-date='" + date + "'] .fc-event"
            ).filter(new Locator.FilterOptions().setHasText(title));

            PlaywrightAssertions.assertThat(event).hasCount(0);
        }
    }

    @Test
    void deleteSingleTaskInScheduleTest() {
        String title = "スケジュール単体削除テスト";

        LocalDate startDate = LocalDate.of(2026, 11, 15);
        LocalDate endDate = LocalDate.of(2026, 11, 29);
        LocalDate targetDate = LocalDate.of(2026, 11, 16);

        testDataHelper.createUser();
        openCalendar();

        // 毎日繰り返しの予定を登録
        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(title);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");
        page.locator("#cycleType").selectOption("daily");
        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isHidden();

        // 登録された予定を開く
        page.locator(".fc-daygrid-day[data-date='" + targetDate + "'] .fc-event")
                .filter(new Locator.FilterOptions().setHasText(title))
                .click();

        // 削除ボタン
        page.locator("#taskDeleteButton").click();
        page.locator("#updateSingleButton").click();

        PlaywrightAssertions.assertThat(page.locator("#taskSheet")).isHidden();

        // 11/16だけ削除されていること
        for (int day = 15; day <= 29; day++) {
            String date = String.format("2026-11-%02d", day);

            int expectedCount = day == 16 ? 0 : 1;

            assertThat(
                page.locator(".fc-daygrid-day[data-date='" + date + "']")
                    .locator(".fc-daygrid-event")
            ).hasCount(expectedCount);
        }
    }

    /**
     * 繰り返し設定で終了日未入力
     */
    @Test
    void createScheduleWithoutEndDateTest() {
        String title = "終了日未入力テスト";
        LocalDate startDate = LocalDate.of(2026, 11, 15);

        testDataHelper.createUser();
        openCalendar();

        // 開始日をクリックしてシートを開く
        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(title);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");

        // 毎日繰り返しを設定
        page.locator("#cycleType").selectOption("daily");

        // 終了日は未入力
        page.locator("#endDate").fill("");

        page.locator("#taskSaveButton").click();

        // 終了日のエラーが表示される
        assertThat(page.locator("#endDateError")).isVisible();
        assertThat(page.locator("#endDateError")).hasText("繰り返し終了日を入力してください");
        // シートが閉じないこと
        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * 繰り返し設定で終了日が開始日より前
     */
    @Test
    void createScheduleWithEndDateBeforeStartDateTest() {
        String title = "終了日不正テスト";
        LocalDate startDate = LocalDate.of(2026, 11, 15);
        LocalDate endDate = startDate.minusDays(1);

        testDataHelper.createUser();
        openCalendar();

        // 開始日をクリックしてシートを開く
        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(title);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");

        // 毎日繰り返しを設定
        page.locator("#cycleType").selectOption("daily");

        // 開始日より前の日付を終了日に指定
        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        // 終了日のエラーが表示される
        assertThat(page.locator("#endDateError")).isVisible();
        assertThat(page.locator("#endDateError")).hasText("終了日は開始日以降にしてください");

        // シートが閉じないこと
        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * 週次繰り返しで曜日未選択
     */
    @Test
    void createWeeklyScheduleWithoutCycleValueTest() {
        String title = "曜日未選択テスト";
        LocalDate startDate = LocalDate.of(2026, 11, 15);
        LocalDate endDate = startDate.plusDays(14);

        testDataHelper.createUser();
        openCalendar();

        // 開始日をクリックしてシートを開く
        page.locator(".fc-daygrid-day[data-date='" + startDate + "']").click();

        page.locator("#taskTitle").fill(title);
        page.locator("#taskStartTime").fill("10:00");
        page.locator("#taskDueTime").fill("10:30");

        // 週次繰り返しを設定
        page.locator("#cycleType").selectOption("weekly");

        // 終了日は設定するが、曜日は選択しない
        page.locator("#endDate").fill(endDate.toString());

        page.locator("#taskSaveButton").click();

        // 曜日未選択のエラーが表示される
        assertThat(page.locator("#cycleValueError")).isVisible();
        assertThat(page.locator("#cycleValueError")).hasText("繰り返し曜日を選択してください");

        // シートが閉じないこと
        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * 週表示への切り替え
     */
    @Test
    void switchToWeekViewTest() {
        createUser();

        openCalendar();

        page.locator(".fc-timeGridWeek-button").click();

        assertThat(page.locator(".fc-timeGridWeek-button")).hasClass(Pattern.compile(".*fc-button-active.*"));
        // 週間表示のグリッドが表示され、日付の列が7日分あるか
        assertThat(page.locator(".fc-timegrid")).isVisible();
        assertThat(page.locator(".fc-timegrid-col")).hasCount(8);
    }

    /**
     * 日表示への切り替え
     */
    @Test
    void switchToDayViewTest() {
        createUser();

        openCalendar();

        page.locator(".fc-timeGridDay-button").click();

        assertThat(page.locator(".fc-timeGridDay-button")).hasClass(Pattern.compile(".*fc-button-active.*"));

        assertThat(page.locator(".fc-timegrid")).isVisible();
        assertThat(page.locator(".fc-timegrid-col")).hasCount(2);
    }

    /**
     * 月表示への切り替え
     */
    @Test
    void switchBackToMonthViewTest() {
        createUser();

        openCalendar();

        // 週表示に切り替え
        page.locator(".fc-timeGridWeek-button").click();
        assertThat(page.locator(".fc-timegrid")).isVisible();

        // 月表示に戻す
        page.locator(".fc-dayGridMonth-button").click();

        assertThat(page.locator(".fc-dayGridMonth-button")).hasClass(Pattern.compile(".*fc-button-active.*"));
        assertThat(page.locator(".fc-daygrid")).isVisible();
        assertThat(page.locator(".fc-timegrid")).hasCount(0);
    }

    /**
     * 次月への移動
     */
    @Test
    void navigateToNextMonthTest() {
        createUser();

        openCalendar();

        String currentTitle = page.locator(".fc-toolbar-title").textContent();

        page.locator(".fc-next-button").click();

        assertThat(page.locator(".fc-toolbar-title")).not().hasText(currentTitle);
        assertThat(page.locator(".fc-toolbar-title")).hasText("2026年12月");
    }

    /**
     * 前月への移動
     */
    @Test
    void navigateToPreviousMonthTest() {
        createUser();

        openCalendar();

        String currentTitle = page.locator(".fc-toolbar-title").textContent();

        page.locator(".fc-prev-button").click();

        assertThat(page.locator(".fc-toolbar-title")).not().hasText(currentTitle);
        assertThat(page.locator(".fc-toolbar-title")).hasText("2026年10月");
    }

    /**
     * 今日ボタンで現在日に戻る
     */
    @Test
    void navigateToTodayTest() {
        createUser();

        openCalendar();

        String currentTitle = page.locator(".fc-toolbar-title").textContent();

        // 次月へ移動
        page.locator(".fc-next-button").click();

        assertThat(page.locator(".fc-toolbar-title"))
                .not().hasText(currentTitle);

        // 今日ボタンをクリック
        page.locator(".fc-today-button").click();

        assertThat(page.locator(".fc-toolbar-title")).hasText(currentTitle);
    }

    /**
     * 新規登録シートを開く
     */
    private void openNewTaskSheet() {
        String today = testDataHelper.getToday().toString();

        page.locator(".fc-daygrid-day[data-date='" + today + "']").click();

        assertThat(page.locator("#taskSheet")).isVisible();
    }

    /**
     * テスト用ユーザーを作成する
     */
    private void createUser() {
        testDataHelper.createUser();
    }

    /**
     * ログインしてカレンダー画面を開く
     */
    private void openCalendar() {
        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/task/calendar");
    }
}
