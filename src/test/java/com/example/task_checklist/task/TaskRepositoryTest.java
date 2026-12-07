package com.example.task_checklist.task;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.reminder.TaskReminderTarget;
import com.example.task_checklist.schedule.ScheduleRepository;
import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.task.dto.TaskForm;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@SpringBootTest
@Transactional
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long userId;
    private Long otherUserId;

    @BeforeEach
    void setUp() {
        userId = createUser();
        otherUserId = createUser();
    }

    private Long createUser() {
        String email = "task-repository-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name("Test User")
                .email(email)
                .passwordDigest("password")
                .role("user")
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email)
                .orElseThrow()
                .getId();
    }

    private Long createUser(boolean remindEnabled) {
        String email = "task-remind-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name("Test User")
                .email(email)
                .passwordDigest("password")
                .role("user")
                .remindEnabled(remindEnabled)
                .bulkRemindEnabled(false)
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email)
                .orElseThrow()
                .getId();
    }

    private Task createTask(
            Long targetUserId,
            String title,
            LocalDate date,
            LocalTime startTime,
            LocalTime dueTime,
            boolean completed) {

        Task task = Task.builder()
                .userId(targetUserId)
                .title(title)
                .body("")
                .taskDate(date)
                .startTime(startTime)
                .dueTime(dueTime)
                .remindEnabled(false)
                .completed(completed)
                .build();

        taskRepository.save(task);

        return task;
    }

    private Task createReminderTask(
            Long targetUserId,
            String title,
            LocalDateTime remindAt,
            boolean remindEnabled,
            boolean completed) {

        Task task = Task.builder()
                .userId(targetUserId)
                .title(title)
                .body("")
                .taskDate(remindAt.toLocalDate())
                .dueTime(remindAt.toLocalTime())
                .remindAt(remindAt)
                .remindEnabled(remindEnabled)
                .remindMinutesBefore(10)
                .completed(completed)
                .build();

        taskRepository.save(task);

        return task;
    }

    private Long createSchedule(Long targetUserId) {
        Schedule schedule = Schedule.builder()
                .userId(targetUserId)
                .cycleType(0)
                .cycleValue(new String[] {"1", "3", "5"})
                .startDate(LocalDate.of(2026, 11, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .holidayCancel(true)
                .build();

        return scheduleRepository.save(schedule);
    }

    private Task createScheduledTask(
            Long targetUserId,
            Long scheduleId,
            String title,
            LocalDate date) {

        Task task = Task.builder()
                .userId(targetUserId)
                .scheduleId(scheduleId)
                .title(title)
                .body("")
                .taskDate(date)
                .remindEnabled(false)
                .completed(false)
                .build();

        taskRepository.save(task);
        return task;
    }

    @Test
    void 論理削除されたタスクと他ユーザーのタスクの場合_取得できない() {
        Task task = createTask(
                userId,
                "Test Task",
                LocalDate.of(2026, 11, 22),
                LocalTime.of(10, 0),
                LocalTime.of(11, 0),
                false);

        Task otherTask = createTask(
                otherUserId,
                "Other Task",
                LocalDate.of(2026, 11, 22),
                LocalTime.of(12, 0),
                LocalTime.of(13, 0),
                false);

        assertThat(taskRepository.findByIdAndUserId(task.getId(), userId))
                .isPresent();

        assertThat(taskRepository.findByIdAndUserId(otherTask.getId(), userId))
                .isEmpty();

        taskRepository.deleteById(task.getId(), userId);

        assertThat(taskRepository.findByIdAndUserId(task.getId(), userId))
                .isEmpty();

        assertThat(taskRepository.countForList(userId, null, null, null, null))
                .isZero();
    }

    @Test
    void 一覧を取得した場合_検索条件と並び順とページングが反映される() {
        LocalDate date = LocalDate.of(2026, 11, 22);

        createTask(userId, "午後のタスク", date,
                LocalTime.of(14, 0), LocalTime.of(15, 0), false);

        createTask(userId, "午前のタスク", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        createTask(userId, "完了済みタスク", date,
                LocalTime.of(11, 0), LocalTime.of(12, 0), true);

        createTask(otherUserId, "他ユーザーのタスク", date,
                LocalTime.of(8, 0), LocalTime.of(9, 0), false);

        List<Task> allTasks = taskRepository.findForList(
                userId, null, null, null, null, 10, 0);

        assertThat(allTasks)
                .extracting(Task::getTitle)
                .containsExactly("午前のタスク", "完了済みタスク", "午後のタスク");

        List<Task> filteredTasks = taskRepository.findForList(
                userId, "タスク", false, date, date, 10, 0);

        assertThat(filteredTasks).hasSize(2);

        assertThat(taskRepository.countForList(userId, "タスク", false, date, date))
                .isEqualTo(2);

        List<Task> pagedTasks = taskRepository.findForList(
                userId, null, null, null, null, 1, 1);

        assertThat(pagedTasks)
                .hasSize(1)
                .extracting(Task::getTitle)
                .containsExactly("完了済みタスク");
    }

    @Test
    void 本日期限と期限超過の場合_対象のタスクを正しく取得できる() {
        LocalDate today = LocalDate.of(2026, 11, 22);
        LocalTime now = LocalTime.of(12, 0);

        createTask(userId, "本日期限・時刻あり", today,
                LocalTime.of(9, 0), LocalTime.of(13, 0), false);

        createTask(userId, "本日期限・時刻なし", today,
                null, null, false);

        createTask(userId, "期限超過・本日", today,
                LocalTime.of(8, 0), LocalTime.of(10, 0), false);

        createTask(userId, "期限超過・過去日", today.minusDays(1),
                null, null, false);

        createTask(userId, "完了済み", today.minusDays(1),
                null, null, true);

        createTask(otherUserId, "他ユーザー", today.minusDays(1),
                null, null, false);

        List<Task> todayTasks = taskRepository.findTodayTasks(
                userId, today, now);

        assertThat(todayTasks)
                .hasSize(2)
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder(
                        "本日期限・時刻あり",
                        "本日期限・時刻なし");

        List<Task> overdueTasks = taskRepository.findOverdueTasks(
                userId, today, now);

        assertThat(overdueTasks)
                .hasSize(2)
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder(
                        "期限超過・本日",
                        "期限超過・過去日");
    }

    @Test
    void 通知時刻が指定範囲内の場合_個別リマインド対象を取得できる() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 23, 10, 0);
        LocalDateTime from = now.minusSeconds(30);
        LocalDateTime to = now.plusSeconds(30);

        Task targetTask = createReminderTask(
                userId, "通知対象", now, true, false);

        createReminderTask(
                userId, "通知無効", now, false, false);

        createReminderTask(
                userId, "完了済み", now, true, true);

        createReminderTask(
                userId, "時間範囲外", now.plusMinutes(1), true, false);

        List<TaskReminderTarget> result =
                taskRepository.findTaskReminderTargets(from, to);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTaskId()).isEqualTo(targetTask.getId());
        assertThat(result.get(0).getUserId()).isEqualTo(userId);
    }

    @Test
    void ユーザー設定と最終通知日時を指定した場合_通知対象を絞り込める() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 23, 10, 0);

        Long disabledUserId = createUser(false);

        Task targetTask = createReminderTask(
                userId, "通知対象", now, true, false);

        createReminderTask(
                disabledUserId, "ユーザー通知無効", now, true, false);

        Task alreadyRemindedTask = createReminderTask(
                userId, "通知済み", now, true, false);

        Task previouslyRemindedTask = createReminderTask(
                userId, "再通知対象", now, true, false);

        jdbcTemplate.update(
                "UPDATE tasks SET last_reminded_at = ? WHERE id = ?",
                now,
                alreadyRemindedTask.getId());

        jdbcTemplate.update(
                "UPDATE tasks SET last_reminded_at = ? WHERE id = ?",
                now.minusMinutes(1),
                previouslyRemindedTask.getId());

        List<TaskReminderTarget> result =
                taskRepository.findTaskReminderTargets(
                        now.minusSeconds(30),
                        now.plusSeconds(30));

        assertThat(result).hasSize(2);

        assertThat(result)
                .extracting(TaskReminderTarget::getTaskId)
                .containsExactlyInAnyOrder(
                        targetTask.getId(),
                        previouslyRemindedTask.getId());
    }

    @Test
    void カレンダーを取得した場合_自分のタスクを日付と開始時刻順に取得できる() {
        LocalDate date = LocalDate.of(2026, 11, 23);

        Task afternoonTask = createTask(
                userId, "午後のタスク", date,
                LocalTime.of(14, 0), LocalTime.of(15, 0), false);

        Task morningTask = createTask(
                userId, "午前のタスク", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        Task otherUserTask = createTask(
                otherUserId, "他ユーザーのタスク", date,
                LocalTime.of(8, 0), LocalTime.of(9, 0), false);

        Task deletedTask = createTask(
                userId, "削除済みタスク", date,
                LocalTime.of(11, 0), LocalTime.of(12, 0), false);

        taskRepository.deleteById(deletedTask.getId(), userId);

        List<Task> result = taskRepository.findForCalendar(userId);

        assertThat(result).hasSize(2);

        assertThat(result)
                .extracting(Task::getId)
                .containsExactly(morningTask.getId(), afternoonTask.getId());

        Task actual = result.get(0);

        assertThat(actual.getUserId()).isEqualTo(userId);
        assertThat(actual.getTitle()).isEqualTo("午前のタスク");
        assertThat(actual.getTaskDate()).isEqualTo(date);
        assertThat(actual.getStartTime()).isEqualTo(LocalTime.of(9, 0));
        assertThat(actual.getDueTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(actual.getScheduleId()).isNull();
        assertThat(actual.getCompleted()).isFalse();

        assertThat(result)
                .extracting(Task::getId)
                .doesNotContain(otherUserTask.getId(), deletedTask.getId());
    }

    @Test
    void タスク情報を更新した場合_更新内容を取得できる() {
        Task task = createTask(
                userId,
                "更新前",
                LocalDate.of(2026, 11, 23),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                false);

        task.setTitle("更新後");
        task.setBody("更新した本文");
        task.setTaskDate(LocalDate.of(2026, 11, 24));
        task.setStartTime(LocalTime.of(13, 0));
        task.setDueTime(LocalTime.of(14, 0));
        task.setRemindMinutesBefore(30);
        task.setRemindEnabled(true);
        task.setRemindAt(LocalDateTime.of(2026, 11, 24, 13, 30));

        taskRepository.update(task);

        Task updatedTask = taskRepository
                .findByIdAndUserId(task.getId(), userId)
                .orElseThrow();

        assertThat(updatedTask.getTitle()).isEqualTo("更新後");
        assertThat(updatedTask.getBody()).isEqualTo("更新した本文");
        assertThat(updatedTask.getTaskDate()).isEqualTo(LocalDate.of(2026, 11, 24));
        assertThat(updatedTask.getStartTime()).isEqualTo(LocalTime.of(13, 0));
        assertThat(updatedTask.getDueTime()).isEqualTo(LocalTime.of(14, 0));
        assertThat(updatedTask.getRemindMinutesBefore()).isEqualTo(30);
        assertThat(updatedTask.getRemindEnabled()).isTrue();
        assertThat(updatedTask.getRemindAt())
                .isEqualTo(LocalDateTime.of(2026, 11, 24, 13, 30));
    }

    @Test
    void 完了状態を更新した場合_完了と未完了を切り替えられる() {
        Task task = createTask(
                userId,
                "完了切り替えテスト",
                LocalDate.of(2026, 11, 23),
                null,
                null,
                false);

        boolean result = taskRepository.updateCompleted(
                task.getId(), userId, true);

        assertThat(result).isTrue();

        Task updatedTask = taskRepository
                .findByIdAndUserId(task.getId(), userId)
                .orElseThrow();

        assertThat(updatedTask.getCompleted()).isTrue();

        // 未完了に戻せることも確認
        boolean resetResult = taskRepository.updateCompleted(
                task.getId(), userId, false);

        assertThat(resetResult).isTrue();

        Task resetTask = taskRepository
                .findByIdAndUserId(task.getId(), userId)
                .orElseThrow();

        assertThat(resetTask.getCompleted()).isFalse();
    }

    @Test
    void 他ユーザーまたは論理削除済みのタスクの場合_完了状態を更新できない() {
        Task otherTask = createTask(
                otherUserId,
                "他ユーザーのタスク",
                LocalDate.of(2026, 11, 23),
                null,
                null,
                false);

        Task deletedTask = createTask(
                userId,
                "削除済みタスク",
                LocalDate.of(2026, 11, 23),
                null,
                null,
                false);

        taskRepository.deleteById(deletedTask.getId(), userId);

        assertThat(taskRepository.updateCompleted(
                otherTask.getId(), userId, true)).isFalse();

        assertThat(taskRepository.updateCompleted(
                deletedTask.getId(), userId, true)).isFalse();

        // 他ユーザーのタスクは元の所有者から見れば未完了のまま
        Task actual = taskRepository
                .findByIdAndUserId(otherTask.getId(), otherUserId)
                .orElseThrow();

        assertThat(actual.getCompleted()).isFalse();
    }

    @Test
    void 自分のスケジュールにタスクが存在する場合_存在すると判定できる() {
        Long scheduleId = createSchedule(userId);

        createScheduledTask(
                userId,
                scheduleId,
                "Schedule Task",
                LocalDate.of(2026, 11, 24));

        assertThat(taskRepository.existsByScheduleId(scheduleId, userId))
                .isTrue();
    }

    @Test
    void 他ユーザーまたは論理削除済みのタスクの場合_スケジュールの存在確認対象外になる() {
        Long ownScheduleId = createSchedule(userId);
        Long otherScheduleId = createSchedule(otherUserId);

        createScheduledTask(
                otherUserId,
                otherScheduleId,
                "Other User Task",
                LocalDate.of(2026, 11, 24));

        Task deletedTask = createScheduledTask(
                userId,
                ownScheduleId,
                "Deleted Task",
                LocalDate.of(2026, 11, 24));

        taskRepository.deleteById(deletedTask.getId(), userId);

        assertThat(taskRepository.existsByScheduleId(ownScheduleId, userId))
                .isFalse();

        assertThat(taskRepository.existsByScheduleId(otherScheduleId, userId))
                .isFalse();
    }

    @Test
    void スケジュールに紐づくタスクがある場合_日付順に取得できる() {
        Long scheduleId = createSchedule(userId);
        Long otherScheduleId = createSchedule(otherUserId);

        Task laterTask = createScheduledTask(
                userId,
                scheduleId,
                "Later Task",
                LocalDate.of(2026, 11, 26));

        Task earlierTask = createScheduledTask(
                userId,
                scheduleId,
                "Earlier Task",
                LocalDate.of(2026, 11, 24));

        Task otherUserTask = createScheduledTask(
                otherUserId,
                otherScheduleId,
                "Other User Task",
                LocalDate.of(2026, 11, 24));

        Task deletedTask = createScheduledTask(
                userId,
                scheduleId,
                "Deleted Task",
                LocalDate.of(2026, 11, 25));

        taskRepository.deleteById(deletedTask.getId(), userId);

        List<Task> tasks =
                taskRepository.findByScheduleIdAndUserId(scheduleId, userId);

        assertThat(tasks).hasSize(2);

        assertThat(tasks)
                .extracting(Task::getId)
                .containsExactly(earlierTask.getId(), laterTask.getId());

        assertThat(tasks)
                .extracting(Task::getId)
                .doesNotContain(otherUserTask.getId(), deletedTask.getId());
    }

    @Test
    void スケジュールのタスクを切り離した場合_内容を更新できる() {
        Long scheduleId = createSchedule(userId);
        Long otherScheduleId = createSchedule(otherUserId);

        Task firstTask = createScheduledTask(
                userId,
                scheduleId,
                "First Task",
                LocalDate.of(2026, 11, 24));

        Task secondTask = createScheduledTask(
                userId,
                scheduleId,
                "Second Task",
                LocalDate.of(2026, 11, 25));

        Task otherTask = createScheduledTask(
                otherUserId,
                otherScheduleId,
                "Other Task",
                LocalDate.of(2026, 11, 24));

        Task deletedTask = createScheduledTask(
                userId,
                scheduleId,
                "Deleted Task",
                LocalDate.of(2026, 11, 26));

        taskRepository.deleteById(deletedTask.getId(), userId);

        LocalDateTime remindAt =
                LocalDateTime.of(2026, 11, 24, 8, 30);

        TaskForm form = new TaskForm();
        form.setTitle("Updated Task");
        form.setBody("Updated Body");
        form.setTaskDate(LocalDate.of(2026, 11, 24));
        form.setStartTime(LocalTime.of(9, 0));
        form.setDueTime(LocalTime.of(10, 0));
        form.setRemindMinutesBefore(30);
        form.setRemindEnabled(true);
        form.setRemindAt(remindAt);

        int updatedCount =
                taskRepository.detachAllByScheduleId(scheduleId, userId, form);

        assertThat(updatedCount).isEqualTo(2);

        Task updatedFirst = taskRepository
                .findByIdAndUserId(firstTask.getId(), userId)
                .orElseThrow();

        Task updatedSecond = taskRepository
                .findByIdAndUserId(secondTask.getId(), userId)
                .orElseThrow();

        assertThat(updatedFirst.getScheduleId()).isNull();
        assertThat(updatedSecond.getScheduleId()).isNull();

        assertThat(updatedFirst.getTitle()).isEqualTo("Updated Task");
        assertThat(updatedFirst.getBody()).isEqualTo("Updated Body");
        assertThat(updatedFirst.getTaskDate()).isEqualTo(LocalDate.of(2026, 11, 24));
        assertThat(updatedFirst.getStartTime()).isEqualTo(LocalTime.of(9, 0));
        assertThat(updatedFirst.getDueTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(updatedFirst.getRemindMinutesBefore()).isEqualTo(30);
        assertThat(updatedFirst.getRemindEnabled()).isTrue();
        assertThat(updatedFirst.getRemindAt()).isEqualTo(remindAt);

        assertThat(updatedSecond.getTaskDate())
                .isEqualTo(LocalDate.of(2026, 11, 25));

        Task unchangedOther = taskRepository
                .findByIdAndUserId(otherTask.getId(), otherUserId)
                .orElseThrow();

        assertThat(unchangedOther.getScheduleId()).isEqualTo(otherScheduleId);
        assertThat(unchangedOther.getTitle()).isEqualTo("Other Task");

        assertThat(taskRepository.findByIdAndUserId(deletedTask.getId(), userId))
                .isEmpty();
    }

    @Test
    void スケジュールに紐づくタスクを削除した場合_論理削除できる() {
        Long scheduleId = createSchedule(userId);
        Long otherScheduleId = createSchedule(otherUserId);

        Task firstTask = createScheduledTask(
                userId,
                scheduleId,
                "First Task",
                LocalDate.of(2026, 11, 24));

        Task secondTask = createScheduledTask(
                userId,
                scheduleId,
                "Second Task",
                LocalDate.of(2026, 11, 25));

        Task otherTask = createScheduledTask(
                otherUserId,
                otherScheduleId,
                "Other Task",
                LocalDate.of(2026, 11, 24));

        Task alreadyDeletedTask = createScheduledTask(
                userId,
                scheduleId,
                "Already Deleted Task",
                LocalDate.of(2026, 11, 26));

        taskRepository.deleteById(alreadyDeletedTask.getId(), userId);

        int deletedCount =
                taskRepository.deleteAllByScheduleId(scheduleId, userId);

        assertThat(deletedCount).isEqualTo(2);

        assertThat(taskRepository.findByIdAndUserId(firstTask.getId(), userId))
                .isEmpty();

        assertThat(taskRepository.findByIdAndUserId(secondTask.getId(), userId))
                .isEmpty();

        assertThat(taskRepository.findByIdAndUserId(alreadyDeletedTask.getId(), userId))
                .isEmpty();

        assertThat(taskRepository.findByIdAndUserId(otherTask.getId(), otherUserId))
                .isPresent();
    }

    @Test
    void 複数のタスクを指定した場合_最終通知日時を更新できる() {
        Task firstTask = createTask(
                userId, "First Task",
                LocalDate.of(2026, 11, 24),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                false);

        Task secondTask = createTask(
                userId, "Second Task",
                LocalDate.of(2026, 11, 24),
                LocalTime.of(11, 0),
                LocalTime.of(12, 0),
                false);

        Task otherTask = createTask(
                otherUserId, "Other Task",
                LocalDate.of(2026, 11, 24),
                LocalTime.of(13, 0),
                LocalTime.of(14, 0),
                false);

        LocalDateTime now = LocalDateTime.of(2026, 11, 24, 9, 30);

        int updatedCount = taskRepository.updateLastRemindedAt(
                List.of(firstTask.getId(), secondTask.getId()),
                now);

        assertThat(updatedCount).isEqualTo(2);

        Task updatedFirst = taskRepository
                .findByIdAndUserId(firstTask.getId(), userId)
                .orElseThrow();

        Task updatedSecond = taskRepository
                .findByIdAndUserId(secondTask.getId(), userId)
                .orElseThrow();

        Task unchangedOther = taskRepository
                .findByIdAndUserId(otherTask.getId(), otherUserId)
                .orElseThrow();

        assertThat(updatedFirst.getLastRemindedAt()).isEqualTo(now);
        assertThat(updatedSecond.getLastRemindedAt()).isEqualTo(now);
        assertThat(unchangedOther.getLastRemindedAt()).isNull();
    }

    @Test
    void タスクID一覧が空の場合_最終通知日時の更新件数は0になる() {
        int updatedCount = taskRepository.updateLastRemindedAt(
                List.of(),
                LocalDateTime.of(2026, 11, 24, 9, 30));

        assertThat(updatedCount).isZero();
    }

    @Test
    void 通知条件を満たすタスクがある場合_対象のタスクだけ取得できる() {
        LocalDateTime from =
                LocalDateTime.of(2026, 11, 24, 9, 0);

        LocalDateTime to =
                LocalDateTime.of(2026, 11, 24, 10, 0);

        LocalDateTime targetTime =
                LocalDateTime.of(2026, 11, 24, 9, 30);

        // ユーザーのリマインダーを有効化
        jdbcTemplate.update(
                "UPDATE users SET remind_enabled = TRUE WHERE id IN (?, ?)",
                userId, otherUserId);

        // 取得対象
        Task firstTask = createReminderTask(
                userId, "First Task", targetTime, true, false);

        Task secondTask = createReminderTask(
                userId, "Second Task", targetTime.plusMinutes(10), true, false);

        // タスクのリマインダーが無効
        createReminderTask(
                userId, "Reminder Disabled",
                targetTime, false, false);

        // 通知時刻が範囲外
        createReminderTask(
                userId, "Outside Range",
                to.plusMinutes(1), true, false);

        // 完了済み
        createReminderTask(
                userId, "Completed Task",
                targetTime, true, true);

        // ユーザーのリマインダーが無効
        jdbcTemplate.update(
                "UPDATE users SET remind_enabled = FALSE WHERE id = ?",
                otherUserId);

        createReminderTask(
                otherUserId, "User Reminder Disabled",
                targetTime, true, false);

        // 既に通知済み（通知予定時刻と同じ）
        Task alreadyReminded = createReminderTask(
                userId, "Already Reminded",
                targetTime, true, false);

        jdbcTemplate.update(
                "UPDATE tasks SET last_reminded_at = ? WHERE id = ?",
                targetTime,
                alreadyReminded.getId());

        // 既に論理削除されたタスク
        Task deletedTask = createReminderTask(
                userId, "Deleted Task",
                targetTime, true, false);

        taskRepository.deleteById(deletedTask.getId(), userId);

        // 論理削除されたユーザー
        Long deletedUserId = createUser();

        jdbcTemplate.update(
                "UPDATE users SET remind_enabled = TRUE WHERE id = ?",
                deletedUserId);

        createReminderTask(
                deletedUserId, "Deleted User Task",
                targetTime, true, false);

        jdbcTemplate.update(
                "UPDATE users SET discarded_at = CURRENT_TIMESTAMP WHERE id = ?",
                deletedUserId);

        List<TaskReminderTarget> targets =
                taskRepository.findTaskReminderTargets(from, to);

        assertThat(targets).hasSize(2);

        assertThat(targets)
                .extracting(TaskReminderTarget::getTaskId)
                .containsExactly(firstTask.getId(), secondTask.getId());

        assertThat(targets)
                .extracting(TaskReminderTarget::getUserId)
                .containsOnly(userId);

        assertThat(targets)
                .extracting(TaskReminderTarget::getTitle)
                .containsExactly("First Task", "Second Task");

        assertThat(targets)
                .extracting(TaskReminderTarget::getRemindAt)
                .containsExactly(targetTime, targetTime.plusMinutes(10));

        assertThat(targets.get(0).getEmail())
                .isEqualTo(userRepository.findById(userId)
                        .orElseThrow()
                        .getEmail());
    }

    @Test
    void ダッシュボードの今日のタスクを取得した場合_今日の自分のタスクだけ取得できる() {
        LocalDate today = LocalDate.of(2026, 11, 26);

        // 今日のタスク
        createTask(userId, "午後のタスク", today,
                LocalTime.of(14, 0), LocalTime.of(15, 0), false);

        createTask(userId, "午前のタスク", today,
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        // 完了済み
        createTask(userId, "完了済みタスク", today,
                LocalTime.of(11, 0), LocalTime.of(12, 0), true);

        // 昨日のタスク
        createTask(userId, "昨日のタスク", today.minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        // 明日のタスク
        createTask(userId, "明日のタスク", today.plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        // 他ユーザーの今日のタスク
        createTask(otherUserId, "他ユーザーのタスク", today,
                LocalTime.of(8, 0), LocalTime.of(9, 0), false);

        List<Task> tasks =
                taskRepository.findDashboardTodayTasks(userId, today);

        assertThat(tasks)
                .hasSize(3)
                .extracting(Task::getTitle)
                .containsExactly("午前のタスク", "完了済みタスク", "午後のタスク");
    }

    @Test
    void ダッシュボードの期限超過タスクを取得した場合_未完了の自分のタスクを指定件数まで取得できる() {
        LocalDate today = LocalDate.of(2026, 11, 26);

        // 期限超過タスク
        createTask(userId, "3日前のタスク", today.minusDays(3),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        createTask(userId, "2日前の午後のタスク", today.minusDays(2),
                LocalTime.of(14, 0), LocalTime.of(15, 0), false);

        createTask(userId, "2日前の午前のタスク", today.minusDays(2),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        // 完了済み
        createTask(userId, "完了済みタスク", today.minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), true);

        // 今日のタスク
        createTask(userId, "今日のタスク", today,
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        // 他ユーザーの期限超過タスク
        createTask(otherUserId, "他ユーザーのタスク", today.minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        List<Task> tasks =
                taskRepository.findDashboardOverdueTasks(userId, today, 2);

        assertThat(tasks)
                .hasSize(2)
                .extracting(Task::getTitle)
                .containsExactly("3日前のタスク", "2日前の午前のタスク");
    }

    @Test
    void ダッシュボードの期限超過件数を取得した場合_取得上限に関係なく総件数を返す() {
        LocalDate today = LocalDate.of(2026, 11, 26);

        createTask(userId, "3日前のタスク", today.minusDays(3),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        createTask(userId, "2日前のタスク", today.minusDays(2),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        createTask(userId, "昨日のタスク", today.minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        // 完了済み
        createTask(userId, "完了済みタスク", today.minusDays(1),
                LocalTime.of(11, 0), LocalTime.of(12, 0), true);

        // 今日のタスク
        createTask(userId, "今日のタスク", today,
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        // 他ユーザーのタスク
        createTask(otherUserId, "他ユーザーのタスク", today.minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        int count =
                taskRepository.countDashboardOverdueTasks(userId, today);

        assertThat(count).isEqualTo(3);
    }

    @Test
    void ダッシュボードで検索した場合_論理削除されたタスクを除外する() {
        LocalDate today = LocalDate.of(2026, 11, 26);

        Task todayTask = createTask(
                userId, "削除する今日のタスク", today,
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        Task overdueTask = createTask(
                userId, "削除する期限超過タスク", today.minusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        taskRepository.deleteById(todayTask.getId(), userId);
        taskRepository.deleteById(overdueTask.getId(), userId);

        assertThat(taskRepository.findDashboardTodayTasks(userId, today))
                .isEmpty();

        assertThat(taskRepository.findDashboardOverdueTasks(userId, today, 5))
                .isEmpty();

        assertThat(taskRepository.countDashboardOverdueTasks(userId, today))
                .isZero();
    }
}