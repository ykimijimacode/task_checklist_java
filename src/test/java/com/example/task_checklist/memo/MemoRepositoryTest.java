
package com.example.task_checklist.memo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.memo.dto.Memo;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@SpringBootTest
@Transactional
class MemoRepositoryTest {

    @Autowired
    private MemoRepository memoRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Clock clock;

    private Long userId;
    private Long otherUserId;
    private Long taskId;
    private Long otherTaskId;

    @BeforeEach
    void setUp() {
        userId = createUser();
        otherUserId = createUser();

        taskId = createTask(userId);
        otherTaskId = createTask(otherUserId);
    }

    private Long createUser() {

        String email = "memo-test-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name("Memo Test")
                .email(email)
                .passwordDigest("password")
                .role("user")
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email)
                .orElseThrow()
                .getId();
    }

    private Long createTask(Long userId) {

        Task task = Task.builder()
                .userId(userId)
                .title("Memo Test Task")
                .body("")
                .taskDate(LocalDate.now(clock))
                .completed(false)
                .remindEnabled(false)
                .build();

        return taskRepository.save(task);
    }

    private Long createMemo(Long taskId, Long userId, int position, String body) {

        Memo memo = Memo.builder()
                .taskId(taskId)
                .position(position)
                .body(body)
                .build();

        return memoRepository.save(memo, userId);
    }

    @Test
    void メモを保存した場合_保存した内容を取得できる() {

        Long id = createMemo(taskId, userId, 1, "メモ本文");

        assertThat(id).isNotNull();

        List<Memo> result = memoRepository.findByTaskIdAndUserId(taskId, userId);

        assertThat(result).hasSize(1);

        assertThat(result.get(0).getId()).isEqualTo(id);
        assertThat(result.get(0).getTaskId()).isEqualTo(taskId);
        assertThat(result.get(0).getPosition()).isEqualTo(1);
        assertThat(result.get(0).getBody()).isEqualTo("メモ本文");
    }

    @Test
    void 複数のメモが存在する場合_positionの昇順で取得できる() {

        createMemo(taskId, userId, 3, "3番目");
        createMemo(taskId, userId, 1, "1番目");
        createMemo(taskId, userId, 2, "2番目");

        List<Memo> result = memoRepository.findByTaskIdAndUserId(taskId, userId);

        assertThat(result)
                .extracting(Memo::getPosition)
                .containsExactly(1, 2, 3);
    }

    @Test
    void 他ユーザーのタスクの場合_メモを取得できない() {

        createMemo(otherTaskId, otherUserId, 1, "他ユーザーのメモ");

        List<Memo> result = memoRepository.findByTaskIdAndUserId(otherTaskId, userId);

        assertThat(result).isEmpty();
    }

    @Test
    void メモを指定した場合_対象の1件を削除できる() {

        Long id1 = createMemo(taskId, userId, 1, "メモ1");
        createMemo(taskId, userId, 2, "メモ2");

        int deleted = memoRepository.deleteByIdByTaskIdAndUserId(id1, taskId, userId);

        assertThat(deleted).isEqualTo(1);

        List<Memo> result = memoRepository.findByTaskIdAndUserId(taskId, userId);

        assertThat(result)
                .extracting(Memo::getPosition)
                .containsExactly(2);
    }

    @Test
    void 他ユーザーのメモの場合_削除できない() {

        Long id = createMemo(otherTaskId, otherUserId, 1, "他ユーザーのメモ");

        int deleted = memoRepository.deleteByIdByTaskIdAndUserId(
                id,
                otherTaskId,
                userId);

        assertThat(deleted).isZero();

        assertThat(memoRepository.findByTaskIdAndUserId(otherTaskId, otherUserId))
                .hasSize(1);
    }

    @Test
    void タスクを指定した場合_紐づくメモをすべて削除できる() {

        createMemo(taskId, userId, 1, "メモ1");
        createMemo(taskId, userId, 2, "メモ2");

        int deleted = memoRepository.deleteAllByTaskIdAndUserId(taskId, userId);

        assertThat(deleted).isEqualTo(2);
        assertThat(memoRepository.findByTaskIdAndUserId(taskId, userId))
                .isEmpty();
    }

    @Test
    void 他ユーザーのタスクの場合_メモを一括削除できない() {

        createMemo(otherTaskId, otherUserId, 1, "他ユーザーのメモ");

        int deleted = memoRepository.deleteAllByTaskIdAndUserId(
                otherTaskId,
                userId);

        assertThat(deleted).isZero();

        assertThat(memoRepository.findByTaskIdAndUserId(otherTaskId, otherUserId))
                .hasSize(1);
    }
}
