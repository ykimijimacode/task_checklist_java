package com.example.task_checklist.memo;

import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.example.task_checklist.memo.dto.Memo;

@Repository
public class MemoRepository {

    private final JdbcClient jdbcClient;

    public MemoRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /**
     * タスクに紐づくメモを取得する
     */
    public List<Memo> findByTaskIdAndUserId(Long taskId, Long userId) {

        String sql = """
                SELECT
                    m.id,
                    m.task_id,
                    m.body,
                    m.position,
                    m.created_at,
                    m.updated_at
                FROM memos m
                INNER JOIN tasks t ON t.id = m.task_id
                WHERE m.task_id = :taskId
                  AND t.user_id = :userId
                  AND t.discarded_at IS NULL
                ORDER BY m.position
                """;

        return jdbcClient.sql(sql)
                .param("taskId", taskId)
                .param("userId", userId)
                .query(MEMO_ROW_MAPPER)
                .list();
    }

    /**
     * メモを1件登録する
     */
    public Long save(Memo memo, Long userId) {

        String sql = """
                INSERT INTO memos (
                    task_id,
                    body,
                    position
                )
                SELECT :taskId, :body, :position
                FROM tasks
                WHERE id = :taskId
                  AND user_id = :userId
                  AND discarded_at IS NULL
                RETURNING id
                """;

        return jdbcClient.sql(sql)
                .param("taskId", memo.getTaskId())
                .param("body", memo.getBody())
                .param("position", memo.getPosition())
                .param("userId", userId)
                .query(Long.class)
                .single();
    }

    /**
     * メモを1件削除する
     */
    public int deleteByIdByTaskIdAndUserId(Long id, Long taskId, Long userId) {

        String sql = """
                DELETE FROM memos m
                USING tasks t
                WHERE m.task_id = t.id
                  AND m.id = :id
                  AND m.task_id = :taskId
                  AND t.user_id = :userId
                  AND t.discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("taskId", taskId)
                .param("userId", userId)
                .update();
    }

    /**
     * タスクに紐づくメモをすべて削除する
     */
    public int deleteAllByTaskIdAndUserId(Long taskId, Long userId) {

        String sql = """
                DELETE FROM memos m
                USING tasks t
                WHERE m.task_id = t.id
                  AND m.task_id = :taskId
                  AND t.user_id = :userId
                  AND t.discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("taskId", taskId)
                .param("userId", userId)
                .update();
    }

    private static final RowMapper<Memo> MEMO_ROW_MAPPER = (rs, rowNum) -> Memo.builder()
            .id(rs.getLong("id"))
            .taskId(rs.getLong("task_id"))
            .body(rs.getString("body"))
            .position(rs.getInt("position"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build();
}