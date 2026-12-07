package com.example.task_checklist.remind_history;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import com.example.task_checklist.remind_history.dto.RemindHistory;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Repository
public class RemindHistoryRepository {

    private final JdbcClient jdbcClient;
    private final ObjectMapper objectMapper;

    public RemindHistoryRepository(JdbcClient jdbcClient, ObjectMapper objectMapper) {
        this.jdbcClient = jdbcClient;
        this.objectMapper = objectMapper;
    }

    public Optional<RemindHistory> findByIdAndUserId(Long id, Long userId) {

        String sql = """
                SELECT *
                FROM remind_histories
                WHERE id = :id
                  AND user_id = :userId
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("userId", userId)
                .query((rs, rowNum) -> mapRow(rs))
                .optional();
    }

    public List<RemindHistory> findForList(
            Long userId,
            String subject,
            LocalDate dateFrom,
            LocalDate dateTo,
            int limit,
            int offset) {

        StringBuilder sql = new StringBuilder("""
                SELECT id, user_id, sent_at, subject, body, task_ids
                FROM remind_histories
                WHERE user_id = :userId
                """);

        MapSqlParameterSource params = createListParams(userId, subject, dateFrom, dateTo);

        if (subject != null && !subject.isBlank()) {
            sql.append(" AND subject LIKE :subject");
        }

        if (dateFrom != null) {
            sql.append(" AND sent_at >= :dateFrom");
        }

        if (dateTo != null) {
            sql.append(" AND sent_at < :dateTo");
        }

        sql.append(" ORDER BY sent_at DESC, id DESC");
        sql.append(" LIMIT :limit OFFSET :offset");

        params.addValue("limit", limit);
        params.addValue("offset", offset);

        return jdbcClient.sql(sql.toString())
                .paramSource(params)
                .query((rs, rowNum) -> mapRow(rs))
                .list();
    }

    public int countForList(Long userId, String subject, LocalDate dateFrom, LocalDate dateTo) {

        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM remind_histories
                WHERE user_id = :userId
                """);

        MapSqlParameterSource params = createListParams(userId, subject, dateFrom, dateTo);

        if (subject != null && !subject.isBlank()) {
            sql.append(" AND subject LIKE :subject");
        }

        if (dateFrom != null) {
            sql.append(" AND sent_at >= :dateFrom");
        }

        if (dateTo != null) {
            sql.append(" AND sent_at < :dateTo");
        }

        return jdbcClient.sql(sql.toString())
                .paramSource(params)
                .query(Integer.class)
                .single();
    }

    public Long save(RemindHistory history) {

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
                RETURNING id
                """;

        String taskIdsJson = null;

        if (history.getTaskIds() != null) {
            try {
                taskIdsJson = objectMapper.writeValueAsString(history.getTaskIds());
            } catch (JacksonException e) {
                throw new IllegalStateException("タスクIDのJSON変換に失敗しました", e);
            }
        }

        return jdbcClient.sql(sql)
                .param("userId", history.getUserId())
                .param("sentAt", history.getSentAt())
                .param("subject", history.getSubject())
                .param("body", history.getBody())
                .param("taskIds", taskIdsJson)
                .query(Long.class)
                .single();
    }

    private MapSqlParameterSource createListParams(
            Long userId,
            String subject,
            LocalDate dateFrom,
            LocalDate dateTo) {

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        if (subject != null && !subject.isBlank()) {
            params.addValue("subject", "%" + subject + "%");
        }

        if (dateFrom != null) {
            params.addValue("dateFrom", dateFrom.atStartOfDay());
        }

        if (dateTo != null) {
            params.addValue("dateTo", dateTo.plusDays(1).atStartOfDay());
        }

        return params;
    }

    private RemindHistory mapRow(ResultSet rs) throws SQLException {

        RemindHistory remindHistory = new RemindHistory();

        remindHistory.setId(rs.getLong("id"));
        remindHistory.setUserId(rs.getLong("user_id"));
        remindHistory.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
        remindHistory.setSubject(rs.getString("subject"));
        remindHistory.setBody(rs.getString("body"));

        String jsonStr = rs.getString("task_ids");

        if (jsonStr == null || jsonStr.isBlank()) {
            remindHistory.setTaskIds(Collections.emptyList());
        } else {
            try {
                remindHistory.setTaskIds(
                        objectMapper.readValue(jsonStr, new TypeReference<List<Long>>() {
                        }));
            } catch (JacksonException e) {
                throw new IllegalStateException("JSON配列からList<Long>への変換に失敗しました", e);
            }
        }

        return remindHistory;
    }
}