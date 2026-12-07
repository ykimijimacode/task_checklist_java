package com.example.task_checklist.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.meta.Meta;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.task.dto.TaskListItem;
import com.example.task_checklist.user.User;

class TaskControllerTest extends AbstractControllerIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    private static final String URL = "/user/task/list";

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

    private void createTask(Long taskUserId, String title, LocalDate taskDate) {
        Task task = Task.builder()
                .userId(taskUserId)
                .title(title)
                .body("")
                .taskDate(taskDate)
                .completed(false)
                .remindEnabled(false)
                .build();

        taskRepository.save(task);
    }

    @Test
    void 自分のタスクの場合_自分のタスクだけ取得できる() throws Exception {
        for (int i = 0; i < 3; i++) {
            createTask(userId, "user title", LocalDate.now().plusDays(i));
        }

        for (int i = 0; i < 2; i++) {
            createTask(otherUserId, "other_user title", LocalDate.now().plusDays(i));
        }

        MvcResult result = mockMvc.perform(get(URL).with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/task/list"))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<TaskListItem> tasks =
                (List<TaskListItem>) result.getModelAndView().getModel().get("tasks");

        assertThat(tasks)
                .hasSize(3)
                .allSatisfy(task ->
                        assertThat(task.getTitle()).isEqualTo("user title"))
                .noneSatisfy(task ->
                        assertThat(task.getTitle()).isEqualTo("other_user title"));
    }

    @Test
    void 一ページ目の場合_10件取得できる() throws Exception {
        for (int i = 0; i < 11; i++) {
            createTask(userId, "task " + i, LocalDate.now().plusDays(i));
        }

        MvcResult result = mockMvc.perform(get(URL)
                .param("page", "1")
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/task/list"))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<TaskListItem> tasks =
                (List<TaskListItem>) result.getModelAndView().getModel().get("tasks");

        assertThat(tasks).hasSize(10);

        Meta meta = (Meta) result.getModelAndView().getModel().get("meta");

        assertThat(meta.currentPage()).isEqualTo(1);
        assertThat(meta.totalPages()).isEqualTo(2);
        assertThat(meta.totalCount()).isEqualTo(11);
    }

    @Test
    void 二ページ目の場合_残りの1件を取得できる() throws Exception {
        for (int i = 0; i < 11; i++) {
            createTask(userId, "task " + i, LocalDate.now().plusDays(i));
        }

        MvcResult result = mockMvc.perform(get(URL)
                .param("page", "2")
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/task/list"))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<TaskListItem> tasks =
                (List<TaskListItem>) result.getModelAndView().getModel().get("tasks");

        assertThat(tasks).hasSize(1);

        Meta meta = (Meta) result.getModelAndView().getModel().get("meta");

        assertThat(meta.currentPage()).isEqualTo(2);
        assertThat(meta.totalPages()).isEqualTo(2);
        assertThat(meta.totalCount()).isEqualTo(11);
    }

    @Test
    void タスク一覧の場合_ページネーション情報をモデルに設定する() throws Exception {
        for (int i = 0; i < 3; i++) {
            createTask(userId, "task " + i, LocalDate.now().plusDays(i));
        }

        MvcResult result = mockMvc.perform(get(URL).with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("meta"))
                .andReturn();

        Meta meta = (Meta) result.getModelAndView().getModel().get("meta");

        assertThat(meta.currentPage()).isEqualTo(1);
        assertThat(meta.totalPages()).isEqualTo(1);
        assertThat(meta.totalCount()).isEqualTo(3);
        assertThat(meta.pageNumbers()).isEqualTo(List.of(1));
        assertThat(meta.paginationUrl()).isEqualTo(URL);
    }

    @Test
    void 未ログインの場合_ログイン画面へリダイレクトする() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}