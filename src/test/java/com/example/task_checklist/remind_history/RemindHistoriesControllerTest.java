
package com.example.task_checklist.remind_history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.meta.Meta;
import com.example.task_checklist.remind_history.dto.RemindHistory;
import com.example.task_checklist.remind_history.dto.RemindHistoryForm;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.user.User;

class RemindHistoriesControllerTest extends AbstractControllerIntegrationTest {

    @Autowired
    private RemindHistoryRepository remindHistoryRepository;

    private static final String URL = "/user/remind-history/list";

    private Long userId;
    private Long otherUserId;
    private CustomUserDetails loginUser;

    @BeforeEach
    void setUp() {

        User user = testDataHelper.createUser("RemindHistories Test");
        userId = user.getId();

        User otherUser = testDataHelper.createUser("Other User");
        otherUserId = otherUser.getId();

        loginUser = testDataHelper.getLoginUser(user.getEmail());
    }

    private void createHistory(Long targetUserId, LocalDateTime sentAt, String subject) {

        RemindHistory history = RemindHistory.builder()
                .userId(targetUserId)
                .sentAt(sentAt)
                .subject(subject)
                .body("テスト本文")
                .taskIds(List.of(1L, 2L))
                .build();

        remindHistoryRepository.save(history);
    }

    @Test
    void 自分の履歴が存在する場合_自分の履歴のみ取得する() throws Exception {

        createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "自分の履歴A");
        createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "自分の履歴B");
        createHistory(otherUserId, LocalDateTime.of(2026, 12, 3, 10, 0), "他ユーザーの履歴");

        MvcResult result = mockMvc.perform(get(URL).with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/remind_history/list"))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<RemindHistoryForm> histories =
                (List<RemindHistoryForm>) result.getModelAndView().getModel().get("histories");

        assertThat(histories)
                .extracting(RemindHistoryForm::subject)
                .containsExactlyInAnyOrder("自分の履歴A", "自分の履歴B");
    }

    @Test
    void 件名を指定した場合_部分一致で検索できる() throws Exception {

        createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "タスクAのリマインド");
        createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "タスクBのリマインド");
        createHistory(userId, LocalDateTime.of(2026, 12, 3, 10, 0), "別件のお知らせ");

        MvcResult result = mockMvc.perform(get(URL)
                .param("subject", "リマインド")
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andReturn();

        @SuppressWarnings("unchecked")
        List<RemindHistoryForm> histories =
                (List<RemindHistoryForm>) result.getModelAndView().getModel().get("histories");

        assertThat(histories)
                .extracting(RemindHistoryForm::subject)
                .hasSize(2)
                .allMatch(subject -> subject.contains("リマインド"));
    }

    @Test
    void 送信日の範囲を指定した場合_範囲内の履歴を取得できる() throws Exception {

        createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "開始日前");
        createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "対象A");
        createHistory(userId, LocalDateTime.of(2026, 12, 3, 10, 0), "対象B");
        createHistory(userId, LocalDateTime.of(2026, 12, 4, 0, 0), "終了日翌日");

        MvcResult result = mockMvc.perform(get(URL)
                .param("date_from", "2026-12-02")
                .param("date_to", "2026-12-03")
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andReturn();

        @SuppressWarnings("unchecked")
        List<RemindHistoryForm> histories =
                (List<RemindHistoryForm>) result.getModelAndView().getModel().get("histories");

        assertThat(histories)
                .extracting(RemindHistoryForm::subject)
                .containsExactlyInAnyOrder("対象A", "対象B");
    }

    @Test
    void 二ページ目を指定した場合_残りの1件を取得する() throws Exception {

        for (int i = 0; i < 11; i++) {
            createHistory(
                    userId,
                    LocalDateTime.of(2026, 12, 1, 10, 0).plusMinutes(i),
                    "履歴" + i);
        }

        MvcResult result = mockMvc.perform(get(URL)
                .param("page", "2")
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andReturn();

        @SuppressWarnings("unchecked")
        List<RemindHistoryForm> histories =
                (List<RemindHistoryForm>) result.getModelAndView().getModel().get("histories");

        assertThat(histories).hasSize(1);

        Meta meta = (Meta) result.getModelAndView().getModel().get("meta");

        assertThat(meta.currentPage()).isEqualTo(2);
        assertThat(meta.totalPages()).isEqualTo(2);
        assertThat(meta.totalCount()).isEqualTo(11);
    }

    @Test
    void 検索条件を指定した場合_Modelに検索条件とページ情報を設定する() throws Exception {

        createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "リマインド");

        MvcResult result = mockMvc.perform(get(URL)
                .param("subject", "リマインド")
                .param("date_from", "2026-12-01")
                .param("date_to", "2026-12-03")
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andReturn();

        Map<String, Object> model = result.getModelAndView().getModel();

        assertThat(model.get("subject")).isEqualTo("リマインド");
        assertThat(model.get("dateFrom")).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(model.get("dateTo")).isEqualTo(LocalDate.of(2026, 12, 3));

        @SuppressWarnings("unchecked")
        Map<String, Object> paginationParams =
                (Map<String, Object>) model.get("paginationParams");

        assertThat(paginationParams.get("subject")).isEqualTo("リマインド");
        assertThat(paginationParams.get("date_from")).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(paginationParams.get("date_to")).isEqualTo(LocalDate.of(2026, 12, 3));

        Meta meta = (Meta) model.get("meta");

        assertThat(meta.currentPage()).isEqualTo(1);
        assertThat(meta.totalPages()).isEqualTo(1);
        assertThat(meta.totalCount()).isEqualTo(1);
        assertThat(meta.paginationUrl()).isEqualTo(URL);
    }

    @Test
    void 未認証の場合_ログイン画面へリダイレクトする() throws Exception {

        mockMvc.perform(get(URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
