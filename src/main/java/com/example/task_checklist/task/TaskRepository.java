
package com.example.task_checklist.task;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.example.task_checklist.reminder.TaskReminderTarget;
import com.example.task_checklist.task.dto.TaskForm;

@Repository
public class TaskRepository {

    private final JdbcClient jdbcClient;

    public TaskRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // --------------------------------------------------
    // SELECT
    // --------------------------------------------------

    public Optional<Task> findByIdAndUserId(Long id, Long userId) {

        String sql = """
                SELECT *
                FROM tasks
                WHERE id = :id
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("userId", userId)
                .query(TASK_ROW_MAPPER)
                .optional();
    }

    public List<Task> findForList(
            Long userId,
            String title,
            Boolean completed,
            LocalDate dateFrom,
            LocalDate dateTo,
            int limit,
            int offset) {

        MapSqlParameterSource params = new MapSqlParameterSource();

        StringBuilder sql = new StringBuilder("""
                SELECT *
                FROM tasks
                """);

        sql.append(buildListWhere(
                userId, title, completed, dateFrom, dateTo, params));

        sql.append("""
                ORDER BY task_date, start_time, id
                LIMIT :limit OFFSET :offset
                """);

        params.addValue("limit", limit);
        params.addValue("offset", offset);

        return queryTasks(sql.toString(), params);
    }

    public int countForList(
            Long userId,
            String title,
            Boolean completed,
            LocalDate dateFrom,
            LocalDate dateTo) {

        MapSqlParameterSource params = new MapSqlParameterSource();

        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM tasks
                """);

        sql.append(buildListWhere(
                userId, title, completed, dateFrom, dateTo, params));

        return jdbcClient.sql(sql.toString())
                .paramSource(params)
                .query(Integer.class)
                .single();
    }

    public List<Task> findForCalendar(Long userId) {

        String sql = """
                SELECT *
                FROM tasks
                WHERE user_id = :userId
                  AND discarded_at IS NULL
                ORDER BY task_date, start_time, id
                """;

        return jdbcClient.sql(sql)
                .param("userId", userId)
                .query(TASK_ROW_MAPPER)
                .list();
    }

    public boolean existsByScheduleId(Long scheduleId, Long userId) {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM tasks
                    WHERE schedule_id = :scheduleId
                      AND user_id = :userId
                      AND discarded_at IS NULL
                )
                """;

        return jdbcClient.sql(sql)
                .param("scheduleId", scheduleId)
                .param("userId", userId)
                .query(Boolean.class)
                .single();
    }

    public List<Task> findByScheduleIdAndUserId(
            Long scheduleId, Long userId) {

        String sql = """
                SELECT *
                FROM tasks
                WHERE schedule_id = :scheduleId
                  AND user_id = :userId
                  AND discarded_at IS NULL
                ORDER BY task_date, id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("scheduleId", scheduleId)
                .addValue("userId", userId);

        return queryTasks(sql, params);
    }

    public List<Task> findTodayTasks(
            Long userId, LocalDate today, LocalTime now) {

        String sql = """
                SELECT *
                FROM tasks
                WHERE user_id = :userId
                  AND completed = FALSE
                  AND discarded_at IS NULL
                  AND task_date = :today
                  AND (
                      due_time IS NULL
                      OR due_time >= :now
                  )
                ORDER BY task_date, due_time, id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("today", today)
                .addValue("now", now);

        return queryTasks(sql, params);
    }

    public List<Task> findOverdueTasks(
            Long userId, LocalDate today, LocalTime now) {

        String sql = """
                SELECT *
                FROM tasks
                WHERE user_id = :userId
                  AND completed = FALSE
                  AND discarded_at IS NULL
                  AND (
                      task_date < :today
                      OR (task_date = :today AND due_time < :now)
                  )
                ORDER BY task_date, due_time, id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("today", today)
                .addValue("now", now);

        return queryTasks(sql, params);
    }

    public List<TaskReminderTarget> findTaskReminderTargets(
            LocalDateTime from, LocalDateTime to) {

        String sql = """
                SELECT
                    tasks.id,
                    tasks.user_id,
                    tasks.title,
                    tasks.task_date,
                    tasks.due_time,
                    tasks.remind_at,
                    users.email
                FROM tasks
                INNER JOIN users
                    ON users.id = tasks.user_id
                WHERE tasks.remind_enabled = TRUE
                  AND tasks.remind_at BETWEEN :from AND :to
                  AND tasks.completed = FALSE
                  AND tasks.discarded_at IS NULL
                  AND users.remind_enabled = TRUE
                  AND users.discarded_at IS NULL
                  AND (
                      tasks.last_reminded_at IS NULL
                      OR tasks.last_reminded_at < tasks.remind_at
                  )
                ORDER BY tasks.user_id, tasks.remind_at, tasks.id
                """;

        return jdbcClient.sql(sql)
                .param("from", from)
                .param("to", to)
                .query(REMINDER_TARGET_ROW_MAPPER)
                .list();
    }

    public List<Task> findDashboardTodayTasks(
            Long userId, LocalDate today) {

        String sql = """
                SELECT *
                FROM tasks
                WHERE user_id = :userId
                  AND task_date = :today
                  AND discarded_at IS NULL
                ORDER BY task_date, due_time, id
                """;

        return jdbcClient.sql(sql)
                .param("userId", userId)
                .param("today", today)
                .query(TASK_ROW_MAPPER)
                .list();
    }

    public List<Task> findDashboardOverdueTasks(
            Long userId, LocalDate today, int limit) {

        String sql = """
                SELECT *
                FROM tasks
                WHERE user_id = :userId
                  AND task_date < :today
                  AND completed = FALSE
                  AND discarded_at IS NULL
                ORDER BY task_date, due_time, id
                LIMIT :limit
                """;

        return jdbcClient.sql(sql)
                .param("userId", userId)
                .param("today", today)
                .param("limit", limit)
                .query(TASK_ROW_MAPPER)
                .list();
    }

    public int countDashboardOverdueTasks(
            Long userId, LocalDate today) {

        String sql = """
                SELECT COUNT(*)
                FROM tasks
                WHERE user_id = :userId
                  AND task_date < :today
                  AND completed = FALSE
                  AND discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("userId", userId)
                .param("today", today)
                .query(Integer.class)
                .single();
    }

    // --------------------------------------------------
    // INSERT
    // --------------------------------------------------

    public Long save(Task task) {

        String sql = """
                INSERT INTO tasks (
                    user_id,
                    schedule_id,
                    title,
                    body,
                    task_date,
                    start_time,
                    due_time,
                    remind_minutes_before,
                    remind_enabled,
                    remind_at,
                    completed
                )
                VALUES (
                    :userId,
                    :scheduleId,
                    :title,
                    :body,
                    :taskDate,
                    :startTime,
                    :dueTime,
                    :remindMinutesBefore,
                    :remindEnabled,
                    :remindAt,
                    :completed
                )
                RETURNING id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", task.getUserId())
                .addValue("scheduleId", task.getScheduleId())
                .addValue("title", task.getTitle())
                .addValue("body", task.getBody())
                .addValue("taskDate", task.getTaskDate())
                .addValue("startTime", task.getStartTime())
                .addValue("dueTime", task.getDueTime())
                .addValue("remindMinutesBefore", task.getRemindMinutesBefore())
                .addValue("remindEnabled", task.getRemindEnabled())
                .addValue("remindAt", task.getRemindAt())
                .addValue("completed", task.getCompleted());

        Long id = jdbcClient.sql(sql)
                .paramSource(params)
                .query(Long.class)
                .single();

        task.setId(id);

        return id;
    }

    // --------------------------------------------------
    // UPDATE
    // --------------------------------------------------

    public void update(Task task) {

        String sql = """
                UPDATE tasks
                SET schedule_id = :scheduleId,
                    title = :title,
                    body = :body,
                    task_date = :taskDate,
                    start_time = :startTime,
                    due_time = :dueTime,
                    remind_minutes_before = :remindMinutesBefore,
                    remind_enabled = :remindEnabled,
                    remind_at = :remindAt,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :id
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("scheduleId", task.getScheduleId())
                .addValue("title", task.getTitle())
                .addValue("body", task.getBody())
                .addValue("taskDate", task.getTaskDate())
                .addValue("startTime", task.getStartTime())
                .addValue("dueTime", task.getDueTime())
                .addValue("remindMinutesBefore", task.getRemindMinutesBefore())
                .addValue("remindEnabled", task.getRemindEnabled())
                .addValue("remindAt", task.getRemindAt())
                .addValue("id", task.getId())
                .addValue("userId", task.getUserId());

        jdbcClient.sql(sql)
                .paramSource(params)
                .update();
    }

    public boolean updateCompleted(
            Long taskId, Long userId, boolean completed) {

        String sql = """
                UPDATE tasks
                SET completed = :completed,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :taskId
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("completed", completed)
                .param("taskId", taskId)
                .param("userId", userId)
                .update() > 0;
    }

    public int updateLastRemindedAt(
            List<Long> taskIds, LocalDateTime now) {

        if (taskIds.isEmpty()) {
            return 0;
        }

        String sql = """
                UPDATE tasks
                SET last_reminded_at = :now,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id IN (:taskIds)
                """;

        return jdbcClient.sql(sql)
                .param("now", now)
                .param("taskIds", taskIds)
                .update();
    }

    public int detachAllByScheduleId(
            Long scheduleId, Long userId, TaskForm taskForm) {

        String sql = """
                UPDATE tasks
                SET schedule_id = NULL,
                    user_id = :userId,
                    title = :title,
                    body = :body,
                    start_time = :startTime,
                    due_time = :dueTime,
                    remind_minutes_before = :remindMinutesBefore,
                    remind_enabled = :remindEnabled,
                    remind_at = :remindAt,
                    updated_at = CURRENT_TIMESTAMP
                WHERE schedule_id = :scheduleId
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("title", taskForm.getTitle())
                .addValue("body", taskForm.getBody())
                .addValue("startTime", taskForm.getStartTime())
                .addValue("dueTime", taskForm.getDueTime())
                .addValue("remindMinutesBefore", taskForm.getRemindMinutesBefore())
                .addValue("remindEnabled", taskForm.getRemindEnabled())
                .addValue("remindAt", taskForm.getRemindAt())
                .addValue("scheduleId", scheduleId);

        return jdbcClient.sql(sql)
                .paramSource(params)
                .update();
    }

    // --------------------------------------------------
    // DELETE（論理削除）
    // --------------------------------------------------

    public void deleteById(Long id, Long userId) {

        String sql = """
                UPDATE tasks
                SET discarded_at = CURRENT_TIMESTAMP,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :id
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        jdbcClient.sql(sql)
                .param("id", id)
                .param("userId", userId)
                .update();
    }

    public int deleteAllByScheduleId(
            Long scheduleId, Long userId) {

        String sql = """
                UPDATE tasks
                SET discarded_at = CURRENT_TIMESTAMP,
                    updated_at = CURRENT_TIMESTAMP
                WHERE schedule_id = :scheduleId
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("scheduleId", scheduleId)
                .param("userId", userId)
                .update();
    }

    // --------------------------------------------------
    // 動的検索条件
    // --------------------------------------------------

    private String buildListWhere(
            Long userId,
            String title,
            Boolean completed,
            LocalDate dateFrom,
            LocalDate dateTo,
            MapSqlParameterSource params) {

        StringBuilder where = new StringBuilder("""
                WHERE user_id = :userId
                  AND discarded_at IS NULL
                """);

        params.addValue("userId", userId);

        if (title != null && !title.isBlank()) {
            where.append(" AND title LIKE :title");
            params.addValue("title", "%" + title + "%");
        }

        if (completed != null) {
            where.append(" AND completed = :completed");
            params.addValue("completed", completed);
        }

        if (dateFrom != null) {
            where.append(" AND task_date >= :dateFrom");
            params.addValue("dateFrom", dateFrom);
        }

        if (dateTo != null) {
            where.append(" AND task_date <= :dateTo");
            params.addValue("dateTo", dateTo);
        }

        where.append("\n");

        return where.toString();
    }

    // --------------------------------------------------
    // RowMapper
    // --------------------------------------------------

    private static final RowMapper<Task> TASK_ROW_MAPPER = (rs, rowNum) ->
            Task.builder()
                    .id(rs.getLong("id"))
                    .userId(rs.getLong("user_id"))
                    .scheduleId(rs.getObject("schedule_id", Long.class))
                    .title(rs.getString("title"))
                    .body(rs.getString("body"))
                    .taskDate(rs.getObject("task_date", LocalDate.class))
                    .startTime(rs.getObject("start_time", LocalTime.class))
                    .dueTime(rs.getObject("due_time", LocalTime.class))
                    .remindMinutesBefore(
                            rs.getObject("remind_minutes_before", Integer.class))
                    .remindEnabled(rs.getObject("remind_enabled", Boolean.class))
                    .remindAt(toLocalDateTime(rs, "remind_at"))
                    .completed(rs.getObject("completed", Boolean.class))
                    .discardedAt(toLocalDateTime(rs, "discarded_at"))
                    .lastRemindedAt(toLocalDateTime(rs, "last_reminded_at"))
                    .createdAt(toLocalDateTime(rs, "created_at"))
                    .updatedAt(toLocalDateTime(rs, "updated_at"))
                    .build();

    private static final RowMapper<TaskReminderTarget> REMINDER_TARGET_ROW_MAPPER =
            (rs, rowNum) -> TaskReminderTarget.builder()
                    .taskId(rs.getLong("id"))
                    .userId(rs.getLong("user_id"))
                    .email(rs.getString("email"))
                    .title(rs.getString("title"))
                    .taskDate(rs.getObject("task_date", LocalDate.class))
                    .dueTime(rs.getObject("due_time", LocalTime.class))
                    .remindAt(toLocalDateTime(rs, "remind_at"))
                    .build();

    private static LocalDateTime toLocalDateTime(
            ResultSet rs, String column) throws SQLException {

        Timestamp timestamp = rs.getTimestamp(column);

        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }

    private List<Task> queryTasks(
            String sql, SqlParameterSource params) {

        return jdbcClient.sql(sql)
                .paramSource(params)
                .query(TASK_ROW_MAPPER)
                .list();
    }

}
