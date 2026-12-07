
package com.example.task_checklist.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

class DashboardE2ETest extends E2EBaseTest {

    private static final DateTimeFormatter REMIND_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm");

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @Autowired
    private Clock clock;

    /**
     * テスト終了後にテストデータを削除する。
     */
    @AfterEach
    void cleanupTestData() {
        testDataHelper.cleanup();
    }

    /**
     * 基本表示
     */
    @Test
    void dashboardDisplayTest() {

        LocalDate today = testDataHelper.getToday();

        testDataHelper.createUser();

        testDataHelper.createTask(
                "E2E_今日の通常タスク",
                today,
                LocalTime.of(23, 59),
                LocalTime.of(23, 59)
        );

        testDataHelper.createTask(
                "E2E_今日の期限超過タスク",
                today,
                getPastDueTime(),
                getPastDueTime()
        );

        testDataHelper.createTask(
                "E2E_昨日の期限超過タスク",
                today.minusDays(1),
                LocalTime.of(18, 0),
                LocalTime.of(18, 0)
        );

        testDataHelper.createTask(
                "E2E_完了済みタスク",
                today,
                LocalTime.of(12, 0),
                LocalTime.of(12, 0),
                true,
                null
        );

        testDataHelper.createTask(
                "E2E_削除済みタスク",
                today,
                LocalTime.of(12, 0),
                LocalTime.of(12, 0),
                false,
                today.atStartOfDay()
        );

        // ログイン
        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        // セクション表示
        PlaywrightAssertions.assertThat(
                page.getByText("今日のタスク")
        ).isVisible();

        PlaywrightAssertions.assertThat(
                page.getByText("次のリマインド")
        ).isVisible();

        // 今日の通常タスク
        PlaywrightAssertions.assertThat(
                page.getByText("E2E_今日の通常タスク")
        ).isVisible();

        // 今日の期限超過タスク
        PlaywrightAssertions.assertThat(
                page.getByText("E2E_今日の期限超過タスク")
        ).isVisible();

        // 今日の完了済みタスク
        PlaywrightAssertions.assertThat(
                page.getByText("E2E_完了済みタスク")
        ).isVisible();

        // 今日の期限超過タスクの赤色表示
        Locator overdueTask = page.locator("li")
                .filter(new Locator.FilterOptions()
                        .setHasText("E2E_今日の期限超過タスク"));

        PlaywrightAssertions.assertThat(overdueTask)
                .isVisible();

        PlaywrightAssertions.assertThat(overdueTask)
                .hasCSS(
                        "background-color",
                        "oklch(0.971 0.013 17.38)"
                );

        PlaywrightAssertions.assertThat(overdueTask)
                .hasCSS(
                        "border-left-color",
                        "oklch(0.637 0.237 25.331)"
                );

        // 期限超過ラベル
        PlaywrightAssertions.assertThat(
                overdueTask.getByText(
                    "期限超過",
                    new Locator.GetByTextOptions().setExact(true)
                )
            ).isVisible();

        // 昨日の期限超過タスク
        PlaywrightAssertions.assertThat(
                page.getByText("E2E_昨日の期限超過タスク")
        ).isVisible();

        page.waitForTimeout(3000);
        // 削除済みタスクは表示されない
        assertEquals(
                0,
                page.getByText("E2E_削除済みタスク").count()
        );
    }

    /**
     * タスクがない場合
     */
    @Test
    void dashboardWithoutTasksTest() {

        testDataHelper.createUser();

        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        // 今日のタスクがない
        PlaywrightAssertions.assertThat(
                page.getByText("今日のタスクはありません。")
        ).isVisible();

        // 期限超過セクションが表示されない
        assertEquals(
                0,
                page.locator("h2")
                        .filter(new Locator.FilterOptions()
                                .setHasText("期限超過"))
                        .count()
        );
    }

    /**
     * 今日のタスクが5件の場合
     */
    @Test
    void dashboardWithFiveTasksTest() {

        LocalDate today = testDataHelper.getToday();

        testDataHelper.createUser();

        IntStream.range(0, 5).forEach(i -> {
            testDataHelper.createTask(
                    "E2E_今日の通常タスク" + i,
                    today,
                    LocalTime.of(18, 0),
                    LocalTime.of(18, 0)
            );
        });
        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        IntStream.range(0, 5).forEach(i -> {
            PlaywrightAssertions.assertThat(
                    page.getByText("E2E_今日の通常タスク" + i)
            ).isVisible();
        });

        // 期限超過セクションが表示されない
        assertEquals(
                0,
                page.locator("h2")
                        .filter(new Locator.FilterOptions()
                                .setHasText("期限超過"))
                        .count()
        );
    }

    /**
     * 今日のタスクが6件の場合
     */
    @Test
    void dashboardWithSixTasksTest() {

        LocalDate today = testDataHelper.getToday();

        testDataHelper.createUser();

        IntStream.range(0, 6).forEach(i -> {
            testDataHelper.createTask(
                    "E2E_今日の通常タスク" + i,
                    today,
                    LocalTime.of(18, 0),
                    LocalTime.of(18, 0)
            );
        });
        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        IntStream.range(0, 6).forEach(i -> {
            PlaywrightAssertions.assertThat(
                    page.getByText("E2E_今日の通常タスク" + i)
            ).isVisible();
        });

        // 期限超過セクションが表示されない
        assertEquals(
                0,
                page.locator("h2")
                        .filter(new Locator.FilterOptions()
                                .setHasText("期限超過"))
                        .count()
        );
    }

    /**
     * 期限超過タスクが5件の場合
     */
    @Test
    void dashboardWithFiveOverdueTasksTest() {

        createOverdueTasks(5);

        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        // 期限超過セクション
        PlaywrightAssertions.assertThat(
                page.locator("h2")
                        .filter(new Locator.FilterOptions()
                                .setHasText("期限超過"))
        ).isVisible();

        // 5件すべて表示される
        assertEquals(
                5,
                page.getByText(
                        Pattern.compile("E2E_期限超過タスク\\d+")
                ).count()
        );

        // 余分な件数表示はない
        assertEquals(
                0,
                page.getByText(
                        Pattern.compile("他 \\d+ 件の期限超過があります")
                ).count()
        );
    }

    /**
     * 期限超過タスクが6件の場合
     */
    @Test
    void dashboardWithSixOverdueTasksTest() {

        createOverdueTasks(6);

        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        // 画面には5件だけ表示される
        assertEquals(
                5,
                page.getByText(
                        Pattern.compile("E2E_期限超過タスク\\d+")
                ).count()
        );

        // 残り1件の案内
        PlaywrightAssertions.assertThat(
                page.getByText("他 1 件の期限超過があります")
        ).isVisible();
    }

    /**
     * リマインドが有効な場合
     */
    @Test
    void dashboardWithReminderEnabledTest() {

        LocalTime remindTime = LocalTime.of(23, 59);

        testDataHelper.createUser(
                "E2Eテストユーザー",
                "e2e-test@example.com",
                true,
                true,
                remindTime
        );

        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        // 次のリマインド時刻を計算
        LocalDateTime now = LocalDateTime.now(clock);

        LocalDateTime expectedRemindTime =
                now.toLocalDate().atTime(remindTime);

        if (expectedRemindTime.isBefore(now)) {
            expectedRemindTime = expectedRemindTime.plusDays(1);
        }

        String expectedText =
                expectedRemindTime.format(REMIND_TIME_FORMATTER);

        // 次のリマインド時刻が表示される
        PlaywrightAssertions.assertThat(
                page.getByText(expectedText)
        ).isVisible();
    }

    /**
     * リマインドが無効な場合
     */
    @Test
    void dashboardWithReminderDisabledTest() {

        testDataHelper.createUser(
                "E2Eテストユーザー",
                "e2e-test@example.com",
                false,
                false,
                null
        );

        login(
                testDataHelper.getEmail(),
                testDataHelper.getPassword()
        );

        // リマインドが設定されていない旨の表示
        PlaywrightAssertions.assertThat(
                page.getByText("リマインドは設定されていません")
        ).isVisible();
    }

    /**
     * 期限超過タスクを指定件数作成する。
     */
    private void createOverdueTasks(int count) {

        LocalDate yesterday =
                testDataHelper.getToday().minusDays(1);

        testDataHelper.createUser();

        for (int i = 1; i <= count; i++) {

            testDataHelper.createTask(
                    "E2E_期限超過タスク" + i,
                    yesterday,
                    LocalTime.of(18, 0),
                    LocalTime.of(18, 0)
            );
        }
    }

    /**
     * 今日の期限超過になる時刻を取得する。
     */
    private LocalTime getPastDueTime() {

        LocalTime now = LocalTime.now(clock);

        if (now.isAfter(LocalTime.of(0, 1))) {
            return now.minusMinutes(1);
        }

        return LocalTime.MIDNIGHT;
    }
}
