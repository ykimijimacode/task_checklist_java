package com.example.task_checklist.reminder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@SpringBootTest
@Transactional
class ReminderServiceTest {

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Clock clock;

    @MockitoBean
    private ReminderMailService reminderMailService;

    @Value("${app.front.url}")
    private String frontendUrl;

    // --------------------------------------------------
    // 個別リマインド
    // --------------------------------------------------

    @Test
    void 個別リマインド_同じユーザーの複数タスクをまとめて送信する() {

        String email = uniqueEmail();
        Long userId = createUser(email, true, false);

        LocalDateTime remindAt = LocalDateTime.now(clock).plusSeconds(10);

        Long taskId1 = createTask(userId, "個別タスク1", LocalDate.now(clock).minusDays(1), LocalTime.of(10, 0), remindAt, true);

        Long taskId2 = createTask(userId, "個別タスク2", LocalDate.now(clock).minusDays(1), LocalTime.of(11, 0), remindAt, true);

        reminderService.sendReminders();

        verify(reminderMailService, times(1)).sendReminder(eq(email), contains("タスク リマインド"),
                argThat(body -> body.contains("個別タスク1") && body.contains("個別タスク2")
                        && body.contains(frontendUrl + "/user/task/list")));

        // 送信履歴が1件保存されている
        Integer historyCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM remind_histories WHERE user_id = ?",
                Integer.class, userId);

        assertEquals(1, historyCount);

        // task_idsに2件のIDが保存されている
        String taskIds = jdbcTemplate.queryForObject("""
                SELECT task_ids::text
                FROM remind_histories
                WHERE user_id = ?
                """, String.class, userId);

        assertTrue(taskIds.contains(taskId1.toString()));
        assertTrue(taskIds.contains(taskId2.toString()));

        // 両方のタスクの送信済み時刻が更新されている
        assertNotNull(findTaskLastRemindedAt(taskId1));
        assertNotNull(findTaskLastRemindedAt(taskId2));
    }

    @Test
    void 個別リマインド_複数ユーザーにはそれぞれ別のメールを送信する() {

        String email1 = uniqueEmail();
        String email2 = uniqueEmail();

        Long userId1 = createUser(email1, true, false);
        Long userId2 = createUser(email2, true, false);

        LocalDateTime remindAt = LocalDateTime.now().plusSeconds(10);

        Long taskId1 = createTask(userId1, "ユーザー1のタスク", LocalDate.now(clock), LocalTime.of(10, 0), remindAt, true);

        Long taskId2 = createTask(userId2, "ユーザー2のタスク", LocalDate.now(clock), LocalTime.of(11, 0), remindAt, true);

        reminderService.sendReminders();

        verify(reminderMailService).sendReminder(eq(email1), anyString(),
                argThat(body -> body.contains("ユーザー1のタスク") && !body.contains("ユーザー2のタスク")));

        verify(reminderMailService).sendReminder(eq(email2), anyString(),
                argThat(body -> body.contains("ユーザー2のタスク") && !body.contains("ユーザー1のタスク")));

        assertNotNull(findTaskLastRemindedAt(taskId1));
        assertNotNull(findTaskLastRemindedAt(taskId2));
    }

    // --------------------------------------------------
    // 一括リマインド
    // --------------------------------------------------

    @Test
    void 一括リマインド_期限超過と本日期日の両方がある場合() {

        String email = uniqueEmail();
        Long userId = createUser(email, false, true);

        Long overdueTaskId = createTask(userId, "期限超過タスク", LocalDate.now(clock).minusDays(1), LocalTime.of(20, 0), null,
                false);

        Long todayTaskId = createTask(userId, "本日期日タスク", LocalDate.now(clock), LocalTime.of(23, 59), null, false);

        reminderService.sendReminders();

        verify(reminderMailService).sendReminder(eq(email), contains("タスク リマインド"),
                argThat(body -> body.contains("■ 期日超過のタスク") && body.contains("期限超過タスク") && body.contains("■ 本日期日のタスク")
                        && body.contains("本日期日タスク") && body.contains(frontendUrl + "/user/task/list")));

        // 一括通知の履歴はtask_idsがNULL
        Boolean taskIdsIsNull = jdbcTemplate.queryForObject("""
                SELECT task_ids IS NULL
                FROM remind_histories
                WHERE user_id = ?
                """, Boolean.class, userId);

        assertTrue(taskIdsIsNull);

        // ユーザーの送信済み時刻が更新されている
        assertNotNull(findUserLastRemindedAt(userId));

        // 一括通知ではタスク個別の送信済み時刻は更新しない
        assertNull(findTaskLastRemindedAt(overdueTaskId));
        assertNull(findTaskLastRemindedAt(todayTaskId));
    }

    @Test
    void 一括リマインド_期限超過タスクだけの場合() {

        String email = uniqueEmail();
        Long userId = createUser(email, false, true);

        createTask(userId, "期限超過タスク", LocalDate.now(clock).minusDays(1), LocalTime.of(20, 0), null, false);

        reminderService.sendReminders();

        verify(reminderMailService).sendReminder(eq(email), anyString(), argThat(
                body -> body.contains("■ 期日超過のタスク") && body.contains("期限超過タスク") && !body.contains("■ 本日期日のタスク")));
    }

    @Test
    void 一括リマインド_本日期日タスクだけの場合() {

        String email = uniqueEmail();
        Long userId = createUser(email, false, true);

        createTask(userId, "本日期日タスク", LocalDate.now(clock), LocalTime.of(23, 59), null, false);

        reminderService.sendReminders();

        verify(reminderMailService).sendReminder(eq(email), anyString(), argThat(
                body -> body.contains("■ 本日期日のタスク") && body.contains("本日期日タスク") && !body.contains("■ 期日超過のタスク")));
    }

    @Test
    void 一括リマインド_対象タスクがなければメールを送信しない() {

        String email = uniqueEmail();
        Long userId = createUser(email, false, true);

        // 対象ユーザーは存在するが、対象タスクは作成しない
        reminderService.sendReminders();

        verify(reminderMailService, never()).sendReminder(eq(email), anyString(), anyString());

        Integer historyCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM remind_histories WHERE user_id = ?",
                Integer.class, userId);

        assertEquals(0, historyCount);

        assertNull(findUserLastRemindedAt(userId));
    }

    @Test
    void 個別リマインド_リマインド時間外はメールを送信しない() {

        String email = uniqueEmail();
        Long userId = createUser(email, true, false);

        LocalDateTime now = LocalDateTime.now(clock);

        Long taskId1 = createTask(
                userId,
                "時間前のタスク",
                now.toLocalDate(),
                LocalTime.of(11, 0),
                now.minusMinutes(1),
                true
        );

        Long taskId2 = createTask(
                userId,
                "時間後のタスク",
                now.toLocalDate(),
                LocalTime.of(12, 0),
                now.plusMinutes(1),
                true
        );

        reminderService.sendReminders();

        verify(reminderMailService, never())
                .sendReminder(anyString(), anyString(), anyString());

        assertNull(findTaskLastRemindedAt(taskId1));
        assertNull(findTaskLastRemindedAt(taskId2));

        Integer historyCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM remind_histories WHERE user_id = ?",
                Integer.class,
                userId
        );

        assertEquals(0, historyCount);
    }

    @Test
    void 個別リマインド_ユーザーのリマインド設定が無効なら送信しない() {

        String email = uniqueEmail();
        Long userId = createUser(email, false, false);

        LocalDateTime remindAt = LocalDateTime.now(clock).plusSeconds(10);

        Long taskId = createTask(
                userId,
                "リマインド対象タスク",
                LocalDate.now(clock),
                LocalTime.of(12, 0),
                remindAt,
                true
        );

        reminderService.sendReminders();

        verify(reminderMailService, never())
                .sendReminder(anyString(), anyString(), anyString());

        assertNull(findTaskLastRemindedAt(taskId));
    }

    @Test
    void 一括リマインド_対象ユーザーの設定が無効なら送信しない() {

        String email = uniqueEmail();
        Long userId = createUser(email, false, false);

        createTask(
                userId,
                "期限超過タスク",
                LocalDate.now(clock).minusDays(1),
                LocalTime.of(10, 0),
                null,
                false
        );

        reminderService.sendReminders();

        verify(reminderMailService, never())
                .sendReminder(anyString(), anyString(), anyString());

        Integer historyCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM remind_histories WHERE user_id = ?",
                Integer.class,
                userId
        );

        assertEquals(0, historyCount);
        assertNull(findUserLastRemindedAt(userId));
    }

    // --------------------------------------------------
    // テスト用ヘルパー
    // --------------------------------------------------

    private Long createUser(String email, boolean remindEnabled, boolean bulkRemindEnabled) {

        User user = User.builder().name("Test User").email(email).passwordDigest("password").role("user")
                .remindEnabled(remindEnabled).bulkRemindEnabled(bulkRemindEnabled)
                .bulkRemindTime(LocalTime.now(clock).withNano(0)).build();

        userRepository.save(user);

        return userRepository.findByEmail(email).orElseThrow().getId();
    }

    private Long createTask(Long userId, String title, LocalDate taskDate, LocalTime dueTime, LocalDateTime remindAt,
            boolean remindEnabled) {

        Task task = Task.builder().userId(userId).title(title).body("").taskDate(taskDate).dueTime(dueTime)
                .remindAt(remindAt).remindEnabled(remindEnabled).completed(false).build();

        return taskRepository.save(task);
    }

    private String uniqueEmail() {
        return "reminder-" + UUID.randomUUID() + "@example.com";
    }

    private LocalDateTime findTaskLastRemindedAt(Long taskId) {
        return jdbcTemplate.queryForObject("SELECT last_reminded_at FROM tasks WHERE id = ?", (rs, rowNum) -> {
            var timestamp = rs.getTimestamp("last_reminded_at");
            return timestamp == null ? null : timestamp.toLocalDateTime();
        }, taskId);
    }

    private LocalDateTime findUserLastRemindedAt(Long userId) {
        return jdbcTemplate.queryForObject("SELECT last_reminded_at FROM users WHERE id = ?", (rs, rowNum) -> {
            var timestamp = rs.getTimestamp("last_reminded_at");
            return timestamp == null ? null : timestamp.toLocalDateTime();
        }, userId);
    }
}