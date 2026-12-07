package com.example.task_checklist.attach;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AttachRepository {

    private final JdbcClient jdbcClient;

    public AttachRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /**
     * タスクに紐づく添付ファイル情報を取得する
     */
    public List<Attach> findByTaskIdAndUserId(Long taskId, Long userId) {

        String sql = """
                SELECT
                    a.id,
                    a.task_id,
                    a.name,
                    a.stored_name,
                    a.created_at,
                    a.updated_at
                FROM attaches a
                INNER JOIN tasks t ON t.id = a.task_id
                WHERE a.task_id = :taskId
                  AND t.user_id = :userId
                  AND t.discarded_at IS NULL
                ORDER BY a.id
                """;

        return jdbcClient.sql(sql)
                .param("taskId", taskId)
                .param("userId", userId)
                .query(ATTACH_ROW_MAPPER)
                .list();
    }

    /**
     * タスクに紐づく添付ファイル数を取得する
     */
    public int countByTaskIdAndUserId(Long taskId, Long userId) {

        String sql = """
                SELECT COUNT(*)
                FROM attaches a
                INNER JOIN tasks t ON t.id = a.task_id
                WHERE a.task_id = :taskId
                  AND t.user_id = :userId
                  AND t.discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("taskId", taskId)
                .param("userId", userId)
                .query(Integer.class)
                .single();
    }

    public Optional<Attach> findByIdAndTaskIdAndUserId(Long id, Long taskId, Long userId) {

        String sql = """
                SELECT
                    a.id,
                    a.task_id,
                    a.name,
                    a.stored_name,
                    a.created_at,
                    a.updated_at
                FROM attaches a
                INNER JOIN tasks t ON t.id = a.task_id
                WHERE a.id = :id
                  AND a.task_id = :taskId
                  AND t.user_id = :userId
                  AND t.discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("taskId", taskId)
                .param("userId", userId)
                .query(ATTACH_ROW_MAPPER)
                .optional();
    }

    /**
     * 添付ファイル情報を登録する
     */
    public Long save(Attach attach, Long userId) {

        String sql = """
                INSERT INTO attaches (
                    task_id,
                    name,
                    stored_name
                )
                SELECT :taskId, :name, :storedName
                FROM tasks
                WHERE id = :taskId
                  AND user_id = :userId
                  AND discarded_at IS NULL
                RETURNING id
                """;

        return jdbcClient.sql(sql)
                .param("taskId", attach.getTaskId())
                .param("name", attach.getName())
                .param("storedName", attach.getStoredName())
                .param("userId", userId)
                .query(Long.class)
                .single();
    }

    /**
     * 添付ファイル情報を削除する
     */
    public int deleteByIdAndTaskIdAndUserId(Long id, Long taskId, Long userId) {

        String sql = """
                DELETE FROM attaches a
                USING tasks t
                WHERE a.task_id = t.id
                  AND a.id = :id
                  AND a.task_id = :taskId
                  AND t.user_id = :userId
                  AND t.discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("taskId", taskId)
                .param("userId", userId)
                .update();
    }

    private static final RowMapper<Attach> ATTACH_ROW_MAPPER = (rs, rowNum) -> Attach.builder()
            .id(rs.getLong("id"))
            .taskId(rs.getLong("task_id"))
            .name(rs.getString("name"))
            .storedName(rs.getString("stored_name"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build();
}