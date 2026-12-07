
package com.example.task_checklist.remind_history;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.remind_history.dto.RemindHistory;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.user.User;

class RemindHistoriesApiControllerTest extends AbstractControllerIntegrationTest {

    @Autowired
    private RemindHistoryRepository remindHistoryRepository;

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

    private RemindHistory createHistory(Long targetUserId) {

        RemindHistory history = RemindHistory.builder()
                .userId(targetUserId)
                .sentAt(LocalDateTime.of(2026, 12, 3, 10, 30))
                .subject("タスクリマインド")
                .body("タスクのリマインド本文です。")
                .taskIds(List.of(100L, 200L))
                .build();

        Long id = remindHistoryRepository.save(history);

        history.setId(id);

        return history;
    }

    @Test
    void 自分の履歴の場合_詳細を取得できる() throws Exception {

        RemindHistory history = createHistory(userId);

        mockMvc.perform(get("/api/v1/remind_histories/{id}", history.getId())
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(history.getId()))
                .andExpect(jsonPath("$.subject").value("タスクリマインド"))
                .andExpect(jsonPath("$.body").value("タスクのリマインド本文です。"))
                .andExpect(jsonPath("$.sentAt").value("2026年12月03日 10:30"));
    }

    @Test
    void 他ユーザーの履歴の場合_詳細を取得できない() throws Exception {

        RemindHistory history = createHistory(otherUserId);

        mockMvc.perform(get("/api/v1/remind_histories/{id}", history.getId())
                .with(user(loginUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 履歴が存在しない場合_詳細を取得できない() throws Exception {

        mockMvc.perform(get("/api/v1/remind_histories/{id}", 999999L)
                .with(user(loginUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 未認証の場合_401を返す() throws Exception {

        mockMvc.perform(get("/api/v1/remind_histories/{id}", 1L))
                .andExpect(status().isUnauthorized());
    }
}
