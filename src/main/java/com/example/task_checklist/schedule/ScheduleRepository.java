package com.example.task_checklist.schedule;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.SqlArrayValue;
import org.springframework.stereotype.Repository;

import com.example.task_checklist.schedule.dto.Schedule;

@Repository
public class ScheduleRepository {

    private final JdbcClient jdbcClient;

    public ScheduleRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /**
     * ユーザーIDを指定してScheduleを取得
     */
    public List<Schedule> findByIdAndUserId(Long id, Long userId) {

        String sql = """
                SELECT *
                FROM schedules
                WHERE id = :id
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("userId", userId)
                .query(SCHEDULE_ROW_MAPPER)
                .list();
    }

    /**
     * Scheduleを新規登録
     */
    public Long save(Schedule schedule) {

        String sql = """
                INSERT INTO schedules (
                    user_id,
                    cycle_type,
                    cycle_value,
                    start_date,
                    end_date,
                    holiday_cancel
                )
                VALUES (
                    :userId,
                    :cycleType,
                    :cycleValue,
                    :startDate,
                    :endDate,
                    :holidayCancel
                )
                RETURNING id
                """;

        Long id = jdbcClient.sql(sql)
                .param("userId", schedule.getUserId())
                .param("cycleType", schedule.getCycleType())
                .param("cycleValue", createCycleValueArray(schedule.getCycleValue()))
                .param("startDate", schedule.getStartDate())
                .param("endDate", schedule.getEndDate())
                .param("holidayCancel", schedule.getHolidayCancel())
                .query(Long.class)
                .single();

        schedule.setId(id);

        return id;
    }

    /**
     * Scheduleを更新
     */
    public void update(Schedule schedule) {

        String sql = """
                UPDATE schedules
                SET cycle_type = :cycleType,
                    cycle_value = :cycleValue,
                    start_date = :startDate,
                    end_date = :endDate,
                    holiday_cancel = :holidayCancel,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :id
                  AND user_id = :userId
                  AND discarded_at IS NULL
                """;

        jdbcClient.sql(sql)
                .param("cycleType", schedule.getCycleType())
                .param("cycleValue", createCycleValueArray(schedule.getCycleValue()))
                .param("startDate", schedule.getStartDate())
                .param("endDate", schedule.getEndDate())
                .param("holidayCancel", schedule.getHolidayCancel())
                .param("id", schedule.getId())
                .param("userId", schedule.getUserId())
                .update();
    }

    /**
     * Scheduleを論理削除
     */
    public void deleteById(Long id, Long userId) {

        String sql = """
                UPDATE schedules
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

    /**
     * PostgreSQLのVARCHAR[]用パラメーターを作成
     */
    private SqlArrayValue createCycleValueArray(String[] cycleValue) {

        String[] values = cycleValue == null ? new String[0] : cycleValue;

        return new SqlArrayValue("varchar", (Object[]) values);
    }

    /**
     * Scheduleの共通RowMapper
     */
    private static final RowMapper<Schedule> SCHEDULE_ROW_MAPPER = (rs, rowNum) -> {

        Array cycleValue = rs.getArray("cycle_value");

        String[] values = null;

        if (cycleValue != null) {
            try {
                values = (String[]) cycleValue.getArray();
            } finally {
                cycleValue.free();
            }
        }

        return Schedule.builder()
                .id(rs.getLong("id"))
                .userId(rs.getLong("user_id"))
                .cycleType(rs.getObject("cycle_type", Integer.class))
                .cycleValue(values)
                .startDate(rs.getObject("start_date", java.time.LocalDate.class))
                .endDate(rs.getObject("end_date", java.time.LocalDate.class))
                .holidayCancel(rs.getObject("holiday_cancel", Boolean.class))
                .discardedAt(toLocalDateTime(rs, "discarded_at"))
                .createdAt(toLocalDateTime(rs, "created_at"))
                .updatedAt(toLocalDateTime(rs, "updated_at"))
                .build();
    };

    /**
     * TimestampをLocalDateTimeに変換
     */
    private static LocalDateTime toLocalDateTime(
            ResultSet rs, String columnName) throws SQLException {

        Timestamp timestamp = rs.getTimestamp(columnName);

        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
