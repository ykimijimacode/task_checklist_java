package com.example.task_checklist.attach;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@SpringBootTest
@Transactional
class AttachRepositoryTest {

    @Autowired
    private AttachRepository attachRepository;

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
        userId = createUser("attach-test");
        otherUserId = createUser("attach-other");

        taskId = createTask(userId);
        otherTaskId = createTask(otherUserId);
    }

    private Long createUser(String prefix) {
        String email = prefix + "-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name("テストユーザー")
                .email(email)
                .passwordDigest("password")
                .role("user")
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email)
                .orElseThrow()
                .getId();
    }

    private Long createTask(Long ownerId) {
        Task task = Task.builder()
                .userId(ownerId)
                .title("テストタスク")
                .body("")
                .taskDate(LocalDate.now(clock))
                .completed(false)
                .remindEnabled(false)
                .build();

        return taskRepository.save(task);
    }

    private Long createAttach(Long targetTaskId, Long ownerId, String name) {
        Attach attach = Attach.builder()
                .taskId(targetTaskId)
                .name(name)
                .storedName(UUID.randomUUID() + ".txt")
                .build();

        return attachRepository.save(attach, ownerId);
    }

    @Test
    void タスクIDとユーザーIDを指定した場合_該当する添付ファイルを取得できる() {
        Long id = createAttach(taskId, userId, "test.txt");

        assertThat(id).isNotNull();

        var attaches = attachRepository.findByTaskIdAndUserId(taskId, userId);

        assertThat(attaches)
                .hasSize(1)
                .first()
                .satisfies(attach -> {
                    assertThat(attach.getId()).isEqualTo(id);
                    assertThat(attach.getName()).isEqualTo("test.txt");
                });
    }

    @Test
    void タスクIDとユーザーIDを指定した場合_添付ファイルをID順に取得できる() {
        Long firstId = createAttach(taskId, userId, "first.txt");
        Long secondId = createAttach(taskId, userId, "second.txt");

        var result = attachRepository.findByTaskIdAndUserId(taskId, userId);

        assertThat(result)
                .hasSize(2)
                .extracting(Attach::getId)
                .containsExactly(firstId, secondId);
    }

    @Test
    void タスクIDとユーザーIDを指定した場合_他ユーザーの添付ファイルは取得できない() {
        createAttach(otherTaskId, otherUserId, "other.txt");

        var result = attachRepository.findByTaskIdAndUserId(otherTaskId, userId);

        assertThat(result).isEmpty();
    }

    @Test
    void タスクIDとユーザーIDを指定した場合_添付ファイル件数を取得できる() {
        createAttach(taskId, userId, "first.txt");
        createAttach(taskId, userId, "second.txt");

        int count = attachRepository.countByTaskIdAndUserId(taskId, userId);

        assertThat(count).isEqualTo(2);
    }

    @Test
    void タスクIDとユーザーIDを指定した場合_他ユーザーの添付ファイルは件数に含まれない() {
        createAttach(otherTaskId, otherUserId, "other.txt");

        int count = attachRepository.countByTaskIdAndUserId(otherTaskId, userId);

        assertThat(count).isZero();
    }

    @Test
    void 添付ファイルIDとタスクIDとユーザーIDを指定した場合_所有者の添付ファイルを取得できる() {
        Long id = createAttach(taskId, userId, "test.txt");

        var result = attachRepository.findByIdAndTaskIdAndUserId(id, taskId, userId);

        assertThat(result)
                .isPresent()
                .get()
                .satisfies(attach -> {
                    assertThat(attach.getId()).isEqualTo(id);
                    assertThat(attach.getName()).isEqualTo("test.txt");
                });
    }

    @Test
    void 添付ファイルIDとタスクIDとユーザーIDを指定した場合_他ユーザーの添付ファイルは取得できない() {
        Long id = createAttach(otherTaskId, otherUserId, "other.txt");

        var result = attachRepository.findByIdAndTaskIdAndUserId(id, otherTaskId, userId);

        assertThat(result).isEmpty();
    }

    @Test
    void 添付ファイルIDとタスクIDとユーザーIDを指定した場合_別タスクを指定した場合は取得できない() {
        Long id = createAttach(taskId, userId, "test.txt");

        var result = attachRepository.findByIdAndTaskIdAndUserId(id, otherTaskId, userId);

        assertThat(result).isEmpty();
    }

    @Test
    void 添付ファイルIDとタスクIDとユーザーIDを指定した場合_添付ファイルを削除できる() {
        Long id = createAttach(taskId, userId, "test.txt");

        int deletedCount = attachRepository.deleteByIdAndTaskIdAndUserId(id, taskId, userId);

        assertThat(deletedCount).isEqualTo(1);
        assertThat(attachRepository.findByIdAndTaskIdAndUserId(id, taskId, userId)).isEmpty();
    }

    @Test
    void 添付ファイルIDとタスクIDとユーザーIDを指定した場合_他ユーザーの場合は削除できない() {
        Long id = createAttach(otherTaskId, otherUserId, "other.txt");

        int deletedCount = attachRepository.deleteByIdAndTaskIdAndUserId(id, otherTaskId, userId);

        assertThat(deletedCount).isZero();
        assertThat(attachRepository.findByIdAndTaskIdAndUserId(
                id, otherTaskId, otherUserId)).isPresent();
    }

    @Test
    void 添付ファイルIDとタスクIDとユーザーIDを指定した場合_別タスクを指定した場合は削除できない() {
        Long id = createAttach(taskId, userId, "test.txt");

        int deletedCount = attachRepository.deleteByIdAndTaskIdAndUserId(id, otherTaskId, userId);

        assertThat(deletedCount).isZero();
        assertThat(attachRepository.findByIdAndTaskIdAndUserId(
                id, taskId, userId)).isPresent();
    }
}