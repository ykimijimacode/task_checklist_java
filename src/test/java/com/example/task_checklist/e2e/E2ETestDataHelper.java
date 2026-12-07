
package com.example.task_checklist.e2e;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.task_checklist.attach.AttachStorageService;

import tools.jackson.databind.ObjectMapper;

@Component
public class E2ETestDataHelper {

    private static final String EMAIL = "e2e-test@example.com";
    private static final String PASSWORD = "e2e-password";
    private static final String EMAIL_NOT_ADMIN = "e2e-user1@example.com";
    private static final String USER_NAME = "E2Eテストユーザー";

    private final JdbcClient jdbcClient;
    private final PasswordEncoder passwordEncoder;
    private Clock clock;
    private AttachStorageService attachStorageService;
    private final ObjectMapper objectMapper;

    public E2ETestDataHelper(JdbcClient jdbcClient, PasswordEncoder passwordEncoder, Clock clock,
            AttachStorageService attachStorageService, ObjectMapper objectMapper) {

        this.jdbcClient = jdbcClient;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.attachStorageService = attachStorageService;
        this.objectMapper = objectMapper;
    }

    /**
     * 基本設定でテスト用ユーザーを作成する。
     */
    public void createUser() {
        cleanup();
        insertUser(USER_NAME, EMAIL, "user", true, true, LocalTime.of(23, 59));
    }

    public void createUser(String name, String email, boolean remindEnabled, boolean bulkRemindEnabled,
            LocalTime bulkRemindTime) {

        cleanup();
        insertUser(name, email, "user", remindEnabled, bulkRemindEnabled, bulkRemindTime);
    }

    public void createAdminUser() {
        cleanup();
        createAdminUserWithoutCleanup();
    }

    public void createAdminUserWithoutCleanup() {
        insertUser(USER_NAME, EMAIL, "admin", true, true, LocalTime.of(23, 59));
    }

    public void createUsers(int count) {
        cleanup();
        createUsersWithoutCleanup(count);
    }

    public void createUsersWithoutCleanup(int count) {
        for (int i = 1; i <= count; i++) {
            insertUser("E2Eテストユーザー" + i, "e2e-user" + i + "@example.com", "user", true, true, LocalTime.of(23, 59));
        }
    }

    private void insertUser(String name, String email, String role, boolean remindEnabled, boolean bulkRemindEnabled,
            LocalTime bulkRemindTime) {

        jdbcClient.sql("""
                INSERT INTO users (
                    name,
                    email,
                    role,
                    password_digest,
                    remind_enabled,
                    bulk_remind_enabled,
                    bulk_remind_time
                )
                VALUES (
                    :name,
                    :email,
                    :role,
                    :password,
                    :remindEnabled,
                    :bulkRemindEnabled,
                    :bulkRemindTime
                )
                """).param("name", name).param("email", email).param("role", role)
                .param("password", passwordEncoder.encode(PASSWORD)).param("remindEnabled", remindEnabled)
                .param("bulkRemindEnabled", bulkRemindEnabled).param("bulkRemindTime", bulkRemindTime).update();
    }

    /**
     * タスクを作成する。 未完了・未削除のタスクとして登録する。
     */
    public void createTask(String title, LocalDate taskDate, LocalTime startTime, LocalTime dueTime) {

        createTask(title, taskDate, startTime, dueTime, false, null);
    }

    public void createTask(String title, LocalDate taskDate, LocalTime startTime, LocalTime dueTime,
            boolean completed) {

        createTask(title, taskDate, startTime, dueTime, completed, null);
    }

    /**
     * 完了状態・削除日時を指定してタスクを作成する。
     */
    public void createTask(String title, LocalDate taskDate, LocalTime startTime, LocalTime dueTime, boolean completed,
            LocalDateTime discardedAt) {
        Long userId = findUserId();
        createTask(userId, title, taskDate, startTime, dueTime, completed, discardedAt);
    }

    /**
     * 完了状態・削除日時を指定してタスクを作成する。
     */
    public void createTask(Long userId, String title, LocalDate taskDate, LocalTime startTime, LocalTime dueTime,
            boolean completed, LocalDateTime discardedAt) {

        jdbcClient.sql("""
                INSERT INTO tasks (
                    user_id,
                    title,
                    task_date,
                    start_time,
                    due_time,
                    completed,
                    discarded_at
                )
                VALUES (
                    :userId,
                    :title,
                    :taskDate,
                    :startTime,
                    :dueTime,
                    :completed,
                    :discardedAt
                )
                """).param("userId", userId).param("title", title).param("taskDate", taskDate)
                .param("startTime", startTime).param("dueTime", dueTime).param("completed", completed)
                .param("discardedAt", discardedAt).update();
    }

    /**
     * テスト用ユーザーのIDを取得する。
     */
    private Long findUserId() {

        return jdbcClient.sql("""
                SELECT id
                FROM users
                WHERE email = :email
                """).param("email", EMAIL).query(Long.class).single();
    }

    public Long createTaskForUser(String email, String title, LocalDate taskDate, LocalTime startTime,
            LocalTime dueTime, boolean completed, LocalDateTime discardedAt) {

        return jdbcClient.sql("""
                INSERT INTO tasks (
                    user_id,
                    title,
                    task_date,
                    start_time,
                    due_time,
                    completed,
                    discarded_at
                )
                SELECT
                    id,
                    :title,
                    :taskDate,
                    :startTime,
                    :dueTime,
                    :completed,
                    :discardedAt
                FROM users
                WHERE email = :email
                RETURNING id
                """).param("email", email).param("title", title).param("taskDate", taskDate)
                .param("startTime", startTime).param("dueTime", dueTime).param("completed", completed)
                .param("discardedAt", discardedAt).query(Long.class).single();
    }

    public void createRemindHistory(LocalDateTime sentAt, String subject, String body,
            List<Long> taskids) {

        createRemindHistory(findUserId(), sentAt, subject, body, taskids);
    }

    public void createRemindHistory(Long userId, LocalDateTime sentAt, String subject, String body,
            List<Long> taskids) {

        String sql = """
                INSERT INTO remind_histories (
                    user_id,
                    sent_at,
                    subject,
                    body,
                    task_ids
                )
                VALUES (
                    :userId,
                    :sentAt,
                    :subject,
                    :body,
                    CAST(:taskIds AS jsonb)
                )
                """;

        String taskIdsJson = null;

        if (taskids != null) {
            taskIdsJson = objectMapper.writeValueAsString(taskids);
        }

        jdbcClient.sql(sql).param("userId", userId).param("sentAt", sentAt).param("subject", subject)
                .param("body", body).param("taskIds", taskIdsJson).update();
    }

    /**
     * テスト用データをすべて削除する。
     */
    public void cleanup() {

        cleanupRemindHistory();
        cleanupMemo();
        cleanupAttach();
        cleanupSchedule();
        cleanupTask();
        cleanupUser();
    }

    /**
     * テスト用ユーザーの関連タスクを削除する。
     */
    public void cleanupTask() {
        jdbcClient.sql("""
                DELETE FROM tasks
                WHERE user_id IN (
                    SELECT id
                    FROM users
                    WHERE email = :email
                       OR email LIKE 'e2e-user%@example.com'
                )
                """).param("email", EMAIL).update();
    }

    /**
     * テスト用ユーザーを削除する。
     */
    public void cleanupUser() {
        jdbcClient.sql("""
                DELETE FROM users
                WHERE email = :email
                   OR email LIKE 'e2e-user%@example.com'
                """).param("email", EMAIL).update();
    }

    public void cleanupSchedule() {
        jdbcClient.sql("""
                DELETE FROM schedules
                WHERE user_id IN (
                    SELECT id FROM users
                    WHERE email = :email
                       OR email LIKE 'e2e-user%@example.com'
                )
                """).param("email", EMAIL).update();
    }

    private void cleanupMemo() {
        jdbcClient.sql("""
                DELETE FROM memos
                WHERE task_id IN (
                    SELECT id
                    FROM tasks
                    WHERE user_id IN (
                        SELECT id
                        FROM users
                        WHERE email = :email
                           OR email LIKE 'e2e-user%@example.com'
                    )
                )
                """).param("email", EMAIL).update();
    }

    private void cleanupAttach() {
        String selectSql = """
                SELECT a.stored_name
                FROM attaches a
                INNER JOIN tasks t ON t.id = a.task_id
                WHERE t.user_id IN (
                    SELECT id
                    FROM users
                    WHERE email = :email
                       OR email LIKE 'e2e-user%@example.com'
                )
                """;

        List<String> storedNames = jdbcClient.sql(selectSql).param("email", EMAIL).query(String.class).list();

        for (String storedName : storedNames) {
            try {
                attachStorageService.delete(storedName);
            } catch (IOException e) {
                throw new RuntimeException("E2E添付ファイルの削除に失敗しました。", e);
            }
        }

        String deleteSql = """
                DELETE FROM attaches
                WHERE task_id IN (
                    SELECT id
                    FROM tasks
                    WHERE user_id IN (
                        SELECT id
                        FROM users
                        WHERE email = :email
                           OR email LIKE 'e2e-user%@example.com'
                    )
                )
                """;

        jdbcClient.sql(deleteSql).param("email", EMAIL).update();
    }

    private void cleanupRemindHistory() {

        jdbcClient.sql("""
                DELETE FROM remind_histories
                WHERE user_id IN (
                    SELECT id FROM users
                    WHERE email = :email
                       OR email LIKE 'e2e-user%@example.com'
                )
                """).param("email", EMAIL).update();
    }

    public String getEmail() {
        return EMAIL;
    }

    public String getEmailNotAdmin() {
        return EMAIL_NOT_ADMIN;
    }

    public String getPassword() {
        return PASSWORD;
    }

    public LocalDate getToday() {
        return LocalDate.now(clock);
    }
}
