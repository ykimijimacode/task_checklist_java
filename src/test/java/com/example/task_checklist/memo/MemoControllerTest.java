package com.example.task_checklist.memo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.memo.dto.Memo;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.user.User;

class MemoControllerTest extends AbstractControllerIntegrationTest {

    @Autowired
    private MemoRepository memoRepository;

    private Long userId;
    private Long taskId;
    private CustomUserDetails loginUser;

    @BeforeEach
    void setUp() {
        User user = testDataHelper.createUser("Memo Test");

        userId = user.getId();
        loginUser = testDataHelper.getLoginUser(user.getEmail());

        taskId = testDataHelper.createTask(userId, "Test Task");
    }

    /**
     * GET メモあり
     */
    @Test
    void メモが存在する場合は一覧を返す() throws Exception {

        memoRepository.save(Memo.builder().taskId(taskId).position(1).body("hello").build(), userId);

        mockMvc.perform(get("/api/v1/tasks/{taskId}/memo", taskId).with(user(loginUser))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[0].body").value("hello"));
    }

    /**
     * GET メモなし
     */
    @Test
    void メモが存在しない場合は空のメモを1件返す() throws Exception {

        mockMvc.perform(get("/api/v1/tasks/{taskId}/memo", taskId).with(user(loginUser))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[0].body").value(""));
    }

    /**
     * PUT 正常系
     */
    @Test
    void 複数メモを更新作成できる() throws Exception {

        memoRepository.save(Memo.builder().taskId(taskId).position(1).body("old1").build(), userId);

        String request = """
                {
                    "memos": [
                        {
                            "position": 1,
                            "body": "new1"
                        },
                        {
                            "position": 2,
                            "body": "new2"
                        }
                    ]
                }
                """;

        mockMvc.perform(put("/api/v1/tasks/{taskId}/memos", taskId).with(user(loginUser)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[0].body").value("new1")).andExpect(jsonPath("$[1].position").value(2))
                .andExpect(jsonPath("$[1].body").value("new2"));

        var memos = memoRepository.findByTaskIdAndUserId(taskId, userId);

        assertThat(memos).hasSize(2);
        assertThat(memos.get(0).getBody()).isEqualTo("new1");
        assertThat(memos.get(1).getBody()).isEqualTo("new2");
    }

    /**
     * PUT 不正データ
     */
    @Test
    void 不正なメモが含まれる場合は全体をロールバックする() throws Exception {

        memoRepository.save(Memo.builder().taskId(taskId).position(1).body("old").build(), userId);

        String request = """
                {
                    "memos": [
                        {
                            "position": 1,
                            "body": "new"
                        },
                        {
                            "position": 2,
                            "body": "new"
                        },
                        {
                            "position": null,
                            "body": null
                        }
                    ]
                }
                """;

        mockMvc.perform(put("/api/v1/tasks/{taskId}/memos", taskId).with(user(loginUser)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isUnprocessableContent());

        var memos = memoRepository.findByTaskIdAndUserId(taskId, userId);

        assertThat(memos).hasSize(1);
        assertThat(memos.get(0).getPosition()).isEqualTo(1);
        assertThat(memos.get(0).getBody()).isEqualTo("old");
    }

    /**
     * GET 他ユーザーのタスク
     */
    @Test
    void 他ユーザーのタスクのメモは取得できない() throws Exception {
        Long otherTaskId = createOtherUserTask();

        mockMvc.perform(get("/api/v1/tasks/{taskId}/memo", otherTaskId)
                .with(user(loginUser)))
                .andExpect(status().isNotFound());
    }

    /**
     * PUT 他ユーザーのタスク
     */
    @Test
    void 他ユーザーのタスクにメモを保存できない() throws Exception {
        User otherUser = testDataHelper.createUser("Other Memo Test");

        Long otherTaskId = testDataHelper.createTask(
                otherUser.getId(),
                "Other User Task");

        memoRepository.save(
                Memo.builder()
                        .taskId(otherTaskId)
                        .position(1)
                        .body("他ユーザーの既存メモ")
                        .build(),
                otherUser.getId());

        String request = """
                {
                    "memos": [
                        {
                            "position": 1,
                            "body": "不正な更新"
                        }
                    ]
                }
                """;

        mockMvc.perform(put("/api/v1/tasks/{taskId}/memos", otherTaskId)
                .with(user(loginUser))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isNotFound());

        var memos = memoRepository.findByTaskIdAndUserId(
                otherTaskId,
                otherUser.getId());

        assertThat(memos).hasSize(1);
        assertThat(memos.get(0).getBody()).isEqualTo("他ユーザーの既存メモ");
    }

    /**
     * 未ログイン
     */
    @Test
    void 未ログインの場合は401を返す() throws Exception {

        mockMvc.perform(get("/api/v1/tasks/{taskId}/memo", taskId)).andExpect(status().isUnauthorized());
    }

    private Long createOtherUserTask() {
        User otherUser = testDataHelper.createUser("Other Memo Test");
        Long otherTaskId = testDataHelper.createTask(otherUser.getId(), "Other User Task");

        memoRepository.save(
                Memo.builder()
                        .taskId(otherTaskId)
                        .position(1)
                        .body("他ユーザーの既存メモ")
                        .build(),
                otherUser.getId()
        );

        return otherTaskId;
    }
}
