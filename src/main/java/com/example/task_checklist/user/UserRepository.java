
package com.example.task_checklist.user;

import java.sql.Time;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcClient jdbcClient;

    public UserRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /**
     * IDからユーザーを取得
     */
    public Optional<User> findById(Long id) {

        String sql = """
                SELECT id, name, email, password_digest, role,
                       remind_minutes_ago, remind_enabled,
                       bulk_remind_time, bulk_remind_enabled, last_reminded_at
                FROM users
                WHERE discarded_at IS NULL
                  AND id = :id
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .query(USER_ROW_MAPPER)
                .optional();
    }

    /**
     * メールアドレスからユーザーを取得
     */
    public Optional<User> findByEmail(String email) {

        String sql = """
                SELECT id, name, email, password_digest, role,
                       NULL AS remind_minutes_ago,
                       NULL AS remind_enabled,
                       NULL AS bulk_remind_time,
                       NULL AS bulk_remind_enabled
                FROM users
                WHERE discarded_at IS NULL
                  AND email = :email
                """;

        return jdbcClient.sql(sql)
                .param("email", email)
                .query(USER_ROW_MAPPER)
                .optional();
    }

    /**
     * ユーザー一覧取得（名前検索・ページネーション）
     */
    public List<User> findForList(String name, int limit, int offset) {

        StringBuilder sql = new StringBuilder("""
                SELECT id, name, email,
                       NULL AS password_digest,
                       role, remind_minutes_ago, remind_enabled,
                       bulk_remind_time, bulk_remind_enabled
                FROM users
                WHERE discarded_at IS NULL
                """);

        MapSqlParameterSource params = new MapSqlParameterSource();

        if (name != null && !name.isBlank()) {
            sql.append(" AND name LIKE :name");
            params.addValue("name", "%" + name + "%");
        }

        sql.append("""
                 ORDER BY id DESC
                 LIMIT :limit OFFSET :offset
                """);

        params.addValue("limit", limit);
        params.addValue("offset", offset);

        return jdbcClient.sql(sql.toString())
                .paramSource(params)
                .query(USER_ROW_MAPPER)
                .list();
    }

    /**
     * ユーザー登録
     */
    public void save(User user) {

        String sql = """
                INSERT INTO users (
                    name,
                    email,
                    password_digest,
                    role,
                    remind_minutes_ago,
                    remind_enabled,
                    bulk_remind_time,
                    bulk_remind_enabled
                )
                VALUES (
                    :name,
                    :email,
                    :passwordDigest,
                    :role,
                    :remindMinutesAgo,
                    :remindEnabled,
                    :bulkRemindTime,
                    :bulkRemindEnabled
                )
                """;

        jdbcClient.sql(sql)
                .param("name", user.getName())
                .param("email", user.getEmail())
                .param("passwordDigest", user.getPasswordDigest())
                .param("role", user.getRole())
                .param("remindMinutesAgo", user.getRemindMinutesAgo())
                .param("remindEnabled", user.getRemindEnabled())
                .param("bulkRemindTime", user.getBulkRemindTime())
                .param("bulkRemindEnabled", user.getBulkRemindEnabled())
                .update();
    }

    /**
     * 管理者によるユーザー情報更新
     */
    public int updateForAdmin(User user) {

        String sql = """
                UPDATE users
                SET name = :name,
                    email = :email,
                    role = :role
                WHERE id = :id
                """;

        return jdbcClient.sql(sql)
                .param("name", user.getName())
                .param("email", user.getEmail())
                .param("role", user.getRole())
                .param("id", user.getId())
                .update();
    }

    /**
     * アカウント情報更新
     */
    public boolean updateForAccount(Long userId, User form) {

        String sql = """
                UPDATE users
                SET name = :name,
                    remind_minutes_ago = :remindMinutesAgo,
                    remind_enabled = :remindEnabled,
                    bulk_remind_time = :bulkRemindTime,
                    bulk_remind_enabled = :bulkRemindEnabled,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :userId
                  AND discarded_at IS NULL
                """;

        int count = jdbcClient.sql(sql)
                .param("name", form.getName())
                .param("remindMinutesAgo", form.getRemindMinutesAgo())
                .param("remindEnabled", form.getRemindEnabled())
                .param("bulkRemindTime", form.getBulkRemindTime())
                .param("bulkRemindEnabled", form.getBulkRemindEnabled())
                .param("userId", userId)
                .update();

        return count > 0;
    }

    /**
     * パスワード更新
     */
    public boolean updatePassword(Long userId, String passwordDigest) {

        String sql = """
                UPDATE users
                SET password_digest = :passwordDigest,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :userId
                  AND discarded_at IS NULL
                """;

        int count = jdbcClient.sql(sql)
                .param("passwordDigest", passwordDigest)
                .param("userId", userId)
                .update();

        return count > 0;
    }

    /**
     * ユーザー一覧件数取得
     */
    public int countForList(String name) {

        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM users
                WHERE discarded_at IS NULL
                """);

        MapSqlParameterSource params = new MapSqlParameterSource();

        if (name != null && !name.isBlank()) {
            sql.append(" AND name LIKE :name");
            params.addValue("name", "%" + name + "%");
        }

        return jdbcClient.sql(sql.toString())
                .paramSource(params)
                .query(Integer.class)
                .single();
    }

    /**
     * ユーザー論理削除
     */
    public int deleteById(Long id) {

        String sql = """
                UPDATE users
                SET discarded_at = CURRENT_TIMESTAMP
                WHERE id = :id
                  AND discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .update();
    }

    /**
     * 一括リマインド対象ユーザー取得
     */
    public List<User> findBulkRemindTargets(
            LocalTime from,
            LocalTime to,
            LocalDateTime todayStart) {

        String timeCondition;

        if (!from.isAfter(to)) {
            timeCondition = "bulk_remind_time BETWEEN :from AND :to";
        } else {
            timeCondition = """
                    (bulk_remind_time >= :from
                     OR bulk_remind_time <= :to)
                    """;
        }

        String sql = """
                SELECT id, name, email,
                       NULL AS password_digest,
                       role, remind_minutes_ago, remind_enabled,
                       bulk_remind_time, bulk_remind_enabled
                FROM users
                WHERE bulk_remind_enabled = TRUE
                  AND %s
                  AND (
                      last_reminded_at IS NULL
                      OR last_reminded_at < :todayStart
                  )
                  AND discarded_at IS NULL
                ORDER BY id
                """.formatted(timeCondition);

        return jdbcClient.sql(sql)
                .param("from", from)
                .param("to", to)
                .param("todayStart", todayStart)
                .query(USER_ROW_MAPPER)
                .list();
    }

    /**
     * 最終リマインド日時更新
     */
    public int updateLastRemindedAt(Long userId, LocalDateTime now) {

        String sql = """
                UPDATE users
                SET last_reminded_at = :now,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :userId
                  AND discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("now", now)
                .param("userId", userId)
                .update();
    }

    /**
     * ユーザー共通RowMapper
     */
    private static final RowMapper<User> USER_ROW_MAPPER = (rs, rowNum) -> {

        Time bulkRemindTime = rs.getTime("bulk_remind_time");

        return User.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .email(rs.getString("email"))
                .passwordDigest(rs.getString("password_digest"))
                .role(rs.getString("role"))
                .remindMinutesAgo(rs.getInt("remind_minutes_ago"))
                .remindEnabled(rs.getBoolean("remind_enabled"))
                .bulkRemindTime(
                        bulkRemindTime != null
                                ? bulkRemindTime.toLocalTime()
                                : null)
                .bulkRemindEnabled(
                        rs.getBoolean("bulk_remind_enabled"))
                .build();
    };
}
