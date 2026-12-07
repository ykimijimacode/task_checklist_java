package com.example.task_checklist.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

@SpringBootTest
class RemindHistoryListE2ETest extends E2EBaseTest {

    @Autowired
    private E2ETestDataHelper testDataHelper;

    @AfterEach
    void cleanup() {
        testDataHelper.cleanup();
    }

    @Test
    void remindHistoryListDisplayTest() {

        testDataHelper.createUser();

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 1, 9, 0),
                "タスクAのリマインド",
                "タスクAの本文です。",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 2, 10, 30),
                "タスクBのリマインド",
                "タスクBの本文です。",
                null
        );

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        assertThat(page.locator("table tbody tr")).hasCount(2);

        assertThat(page.locator("table tbody tr").nth(0))
                .containsText("タスクBのリマインド");

        assertThat(page.locator("table tbody tr").nth(1))
                .containsText("タスクAのリマインド");
    }

    @Test
    void remindHistorySearchBySubjectTest() {
        testDataHelper.createUser();

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 1, 9, 0),
                "タスクAのリマインド",
                "タスクAの本文です。",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 2, 10, 30),
                "タスクBのリマインド",
                "タスクBの本文です。",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 3, 11, 0),
                "別件の通知",
                "別件の本文です。",
                null
        );

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        page.locator("#subject").fill("タスク");
        page.locator("#searchButton").click();

        assertThat(page.locator("table tbody tr")).hasCount(2);

        assertThat(page.locator("table tbody tr").nth(0))
                .containsText("タスクBのリマインド");

        assertThat(page.locator("table tbody tr").nth(1))
                .containsText("タスクAのリマインド");

        assertThat(page.locator("table tbody"))
                .not().containsText("別件の通知");
    }

    @Test
    void remindHistorySearchByDateRangeTest() {
        testDataHelper.createUser();

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 1, 9, 0),
                "期間前の履歴",
                "本文です。",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 2, 10, 0),
                "期間内の履歴A",
                "本文です。",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 3, 10, 0),
                "期間内の履歴B",
                "本文です。",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 4, 9, 0),
                "期間後の履歴",
                "本文です。",
                null
        );

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        page.locator("#date_from").fill("2026-11-02");
        page.locator("#date_to").fill("2026-11-03");
        page.locator("#searchButton").click();

        assertThat(page.locator("table tbody tr")).hasCount(2);

        assertThat(page.locator("table tbody"))
                .containsText("期間内の履歴A");

        assertThat(page.locator("table tbody"))
                .containsText("期間内の履歴B");

        assertThat(page.locator("table tbody"))
                .not().containsText("期間前の履歴");

        assertThat(page.locator("table tbody"))
                .not().containsText("期間後の履歴");
    }

    @Test
    void remindHistoryDetailModalTest() {
        testDataHelper.createUser();

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 2, 10, 30),
                "タスクBのリマインド",
                "タスクBの本文です。",
                null
        );

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        page.locator(".listRow[data-id]")
                .filter(new Locator.FilterOptions()
                        .setHasText("タスクBのリマインド"))
                .click();

        Locator modal = page.locator("#remindHistoryDetailModal");

        assertThat(modal).isVisible();

        assertThat(page.locator("#detailSubject"))
                .hasText("タスクBのリマインド");

        assertThat(page.locator("#detailBody"))
                .hasText("タスクBの本文です。");

        assertThat(page.locator("#detailSentAt"))
                .not().hasText("");

        page.locator("#remindHistoryDetailClose").click();

        assertThat(modal).not().isVisible();
    }

    @Test
    void remindHistoryCombinedSearchTest() {
        testDataHelper.createUser();

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 2, 10, 0),
                "タスクAのリマインド",
                "本文A",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 3, 10, 0),
                "タスクBのリマインド",
                "本文B",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 3, 11, 0),
                "別件の通知",
                "本文C",
                null
        );

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 4, 10, 0),
                "タスクCのリマインド",
                "本文D",
                null
        );

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        page.locator("#subject").fill("タスク");
        page.locator("#date_from").fill("2026-11-03");
        page.locator("#date_to").fill("2026-11-03");
        page.locator("#searchButton").click();

        assertThat(page.locator("table tbody tr")).hasCount(1);
        assertThat(page.locator("table tbody"))
                .containsText("タスクBのリマインド");
    }

    @Test
    void remindHistorySearchNoResultsTest() {
        testDataHelper.createUser();

        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 2, 10, 0),
                "タスクAのリマインド",
                "本文A",
                null
        );

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        page.locator("#subject").fill("存在しない履歴");
        page.locator("#searchButton").click();

        assertThat(page.locator("table tbody tr")).hasCount(0);
    }

    @Test
    void remindHistoryPaginationTest() {
        testDataHelper.createUser();

        for (int i = 1; i <= 12; i++) {
            testDataHelper.createRemindHistory(
                    LocalDateTime.of(2026, 11, 1, 9, 0).plusMinutes(i),
                    "テスト履歴" + i,
                    "本文" + i,
                    null
            );
        }

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        // 1ページ目は10件
        assertThat(page.locator("table tbody tr")).hasCount(10);
        assertThat(page.locator("table tbody"))
                .containsText("テスト履歴12");
        assertThat(page.locator("table tbody"))
                .containsText("テスト履歴3");
        assertThat(page.locator("table tbody"))
                .not().containsText("テスト履歴2");

        // 2ページ目へ移動
        page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions().setName("2")
        ).click();

        assertThat(page).hasURL(
                java.util.regex.Pattern.compile(".*page=2.*")
        );

        assertThat(page.locator("table tbody tr")).hasCount(2);
        assertThat(page.locator("table tbody"))
                .containsText("テスト履歴2");
        assertThat(page.locator("table tbody"))
                .containsText("テスト履歴1");
        assertThat(page.locator("table tbody"))
                .not().containsText("テスト履歴12");

        // 1ページ目へ移動
        page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions()
                        .setName("Go to previous page")
        ).click();

        assertThat(page).hasURL(
                java.util.regex.Pattern.compile(".*page=1.*")
        );

        assertThat(page.locator("table tbody tr")).hasCount(10);
        assertThat(page.locator("table tbody"))
                .containsText("テスト履歴12");
    }

    @Test
    void remindHistoryPaginationWithSearchTest() {
        testDataHelper.createUser();

        // 検索対象の履歴を12件作成
        for (int i = 1; i <= 12; i++) {
            testDataHelper.createRemindHistory(
                    LocalDateTime.of(2026, 11, 1, 9, 0).plusMinutes(i),
                    "検索対象の履歴" + i,
                    "本文" + i,
                    null
            );
        }

        // 検索対象外の履歴
        testDataHelper.createRemindHistory(
                LocalDateTime.of(2026, 11, 2, 9, 0),
                "対象外の履歴",
                "対象外の本文",
                null
        );

        login(testDataHelper.getEmail(), testDataHelper.getPassword());

        page.navigate(BASE_URL + "/user/remind-history/list");

        // 件名で検索
        page.locator("#subject").fill("検索対象");
        page.locator("#searchButton").click();

        // 1ページ目
        assertThat(page.locator("table tbody tr")).hasCount(10);
        assertThat(page.locator("#subject")).hasValue("検索対象");

        // 2ページ目へ移動
        page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions()
                        .setName("2")
                        .setExact(true)
        ).click();

        assertThat(page).hasURL(
                java.util.regex.Pattern.compile(".*page=2.*")
        );

        // 検索条件が維持されている
        assertThat(page.locator("#subject")).hasValue("検索対象");

        // 検索対象の残り2件だけ表示
        assertThat(page.locator("table tbody tr")).hasCount(2);
        assertThat(page.locator("table tbody"))
                .containsText("検索対象の履歴2");
        assertThat(page.locator("table tbody"))
                .containsText("検索対象の履歴1");
        assertThat(page.locator("table tbody"))
                .not().containsText("対象外の履歴");
    }



}