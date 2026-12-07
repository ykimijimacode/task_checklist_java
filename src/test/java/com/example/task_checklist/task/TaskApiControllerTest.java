package com.example.task_checklist.task;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.user.User;

class TaskApiControllerTest extends AbstractControllerIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    private Long userId;
    private Long otherUserId;

    private CustomUserDetails loginUser;

    @BeforeEach
    void setUp() {
        User user = testDataHelper.createUser("Task Test");
        userId = user.getId();

        User otherUser = testDataHelper.createUser("Other User");
        otherUserId = otherUser.getId();

        loginUser = testDataHelper.getLoginUser(user.getEmail());
    }

    private Task createTask(Long targetUserId, String title) {
        Task task = Task.builder()
                .userId(targetUserId)
                .title(title)
                .body("")
                .taskDate(LocalDate.of(2026, 11, 24))
                .completed(false)
                .remindEnabled(false)
                .build();

        taskRepository.save(task);
        return task;
    }

    @Test
    void 自分のタスクの場合_カレンダー用一覧を取得できる() throws Exception {
        createTask(userId, "My Task");
        createTask(userId, "My Second Task");
        createTask(otherUserId, "Other User Task");

        mockMvc.perform(get("/api/v1/tasks/calendar_event")
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("My Task"))
                .andExpect(jsonPath("$[1].title").value("My Second Task"));
    }

    @Test
    void 自分のタスクの場合_詳細を取得できる() throws Exception {
        Task task = createTask(userId, "My Task");

        mockMvc.perform(get("/api/v1/tasks/{id}", task.getId())
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.title").value("My Task"))
                .andExpect(jsonPath("$.taskDate").value("2026年11月24日"));
    }

    @Test
    void 他ユーザーのタスクの場合_詳細を取得できない() throws Exception {
        Task task = createTask(otherUserId, "Other User Task");

        mockMvc.perform(get("/api/v1/tasks/{id}", task.getId())
                .with(user(loginUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 存在しないタスクの場合_詳細を取得できない() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/{id}", 999999L)
                .with(user(loginUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 未認証の場合_カレンダー用一覧の取得時に401を返す() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/calendar_event"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 未認証の場合_タスク詳細の取得時に401を返す() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/{id}", 1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 自分のタスクの場合_完了状態を変更できる() throws Exception {
        Task task = createTask(userId, "完了状態変更テスト");

        mockMvc.perform(put("/api/v1/tasks/{id}/complete", task.getId())
                .with(user(loginUser))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "completed": true
                        }
                        """))
                .andExpect(status().isOk());
    }

    @Test
    void 他ユーザーのタスクの場合_完了状態を変更できない() throws Exception {
        Task task = createTask(otherUserId, "他ユーザーのタスク");

        mockMvc.perform(put("/api/v1/tasks/{id}/complete", task.getId())
                .with(user(loginUser))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "completed": true
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    void 存在しないタスクの場合_完了状態を変更できない() throws Exception {
        Long nonexistentTaskId = -1L;

        mockMvc.perform(put("/api/v1/tasks/{id}/complete", nonexistentTaskId)
                .with(user(loginUser))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "completed": true
                        }
                        """))
                .andExpect(status().isNotFound());
    }
}