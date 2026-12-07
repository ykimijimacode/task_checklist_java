package com.example.task_checklist.schedule;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@SpringBootTest
@Transactional
class ScheduleRepositoryTest {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long createUser() {
        String email = "schedule-test-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name("Schedule Test")
                .email(email)
                .passwordDigest("password")
                .role("user")
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email)
                .orElseThrow()
                .getId();
    }

    private Schedule createSchedule(Long userId) {
        return Schedule.builder()
                .userId(userId)
                .cycleType(0)
                .cycleValue(new String[] { "1", "3", "5" })
                .startDate(LocalDate.of(2026, 11, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .holidayCancel(true)
                .build();
    }

    // --------------------------------------------------
    // save
    // --------------------------------------------------

    @Test
    void save_新規スケジュールを登録する() {
        Long userId = createUser();
        Schedule schedule = createSchedule(userId);

        Long id = scheduleRepository.save(schedule);

        assertNotNull(id);
        assertEquals(id, schedule.getId());

        Schedule saved = scheduleRepository
                .findByIdAndUserId(id, userId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(userId, saved.getUserId());
        assertEquals(0, saved.getCycleType());
        assertArrayEquals(
                new String[] { "1", "3", "5" },
                saved.getCycleValue()
        );
        assertEquals(
                LocalDate.of(2026, 11, 1),
                saved.getStartDate()
        );
        assertEquals(
                LocalDate.of(2026, 12, 31),
                saved.getEndDate()
        );
        assertTrue(saved.getHolidayCancel());

        assertNull(saved.getDiscardedAt());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
    }

    @Test
    void save_cycleValueがnullなら空配列として登録する() {
        Long userId = createUser();

        Schedule schedule = createSchedule(userId);
        schedule.setCycleValue(null);

        Long id = scheduleRepository.save(schedule);

        Schedule saved = scheduleRepository
                .findByIdAndUserId(id, userId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertNotNull(saved.getCycleValue());
        assertEquals(0, saved.getCycleValue().length);
    }

    // --------------------------------------------------
    // findByIdAndUserId
    // --------------------------------------------------

    @Test
    void findByIdAndUserId_IDとユーザーIDが一致するスケジュールを取得する() {
        Long userId = createUser();

        Schedule schedule = createSchedule(userId);
        Long id = scheduleRepository.save(schedule);

        var result = scheduleRepository.findByIdAndUserId(id, userId);

        assertEquals(1, result.size());
        assertEquals(id, result.get(0).getId());
        assertEquals(userId, result.get(0).getUserId());
    }

    @Test
    void findByIdAndUserId_他ユーザーのスケジュールは取得できない() {
        Long ownerId = createUser();
        Long otherUserId = createUser();

        Schedule schedule = createSchedule(ownerId);
        Long id = scheduleRepository.save(schedule);

        var result = scheduleRepository.findByIdAndUserId(id, otherUserId);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByIdAndUserId_存在しないIDなら空リストを返す() {
        Long userId = createUser();

        var result = scheduleRepository.findByIdAndUserId(999999L, userId);

        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------
    // update
    // --------------------------------------------------

    @Test
    void update_スケジュールを更新する() {
        Long userId = createUser();

        Schedule schedule = createSchedule(userId);
        Long id = scheduleRepository.save(schedule);

        schedule.setCycleType(4);
        schedule.setCycleValue(new String[] { "2", "4" });
        schedule.setStartDate(LocalDate.of(2026, 11, 10));
        schedule.setEndDate(LocalDate.of(2027, 1, 31));
        schedule.setHolidayCancel(false);

        scheduleRepository.update(schedule);

        Schedule updated = scheduleRepository
                .findByIdAndUserId(id, userId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(4, updated.getCycleType());
        assertArrayEquals(
                new String[] { "2", "4" },
                updated.getCycleValue()
        );
        assertEquals(
                LocalDate.of(2026, 11, 10),
                updated.getStartDate()
        );
        assertEquals(
                LocalDate.of(2027, 1, 31),
                updated.getEndDate()
        );
        assertFalse(updated.getHolidayCancel());
    }

    @Test
    void update_cycleValueがnullなら空配列に更新する() {
        Long userId = createUser();

        Schedule schedule = createSchedule(userId);
        Long id = scheduleRepository.save(schedule);

        schedule.setCycleValue(null);

        scheduleRepository.update(schedule);

        Schedule updated = scheduleRepository
                .findByIdAndUserId(id, userId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertNotNull(updated.getCycleValue());
        assertEquals(0, updated.getCycleValue().length);
    }

    @Test
    void update_他ユーザーのスケジュールは更新できない() {
        Long ownerId = createUser();
        Long otherUserId = createUser();

        Schedule schedule = createSchedule(ownerId);
        Long id = scheduleRepository.save(schedule);

        schedule.setUserId(otherUserId);
        schedule.setCycleType(4);
        schedule.setHolidayCancel(false);

        scheduleRepository.update(schedule);

        Schedule unchanged = scheduleRepository
                .findByIdAndUserId(id, ownerId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(0, unchanged.getCycleType());
        assertTrue(unchanged.getHolidayCancel());
    }

    // --------------------------------------------------
    // deleteById
    // --------------------------------------------------

    @Test
    void deleteById_スケジュールを論理削除する() {
        Long userId = createUser();

        Schedule schedule = createSchedule(userId);
        Long id = scheduleRepository.save(schedule);

        scheduleRepository.deleteById(id, userId);

        var result = scheduleRepository.findByIdAndUserId(id, userId);

        assertTrue(result.isEmpty());

        LocalDateTimeValue discardedAt = jdbcTemplate.queryForObject(
                """
                SELECT discarded_at
                FROM schedules
                WHERE id = ?
                """,
                (rs, rowNum) -> new LocalDateTimeValue(
                        rs.getTimestamp("discarded_at") != null
                ),
                id
        );

        assertTrue(discardedAt.exists());
    }

    @Test
    void deleteById_他ユーザーのスケジュールは削除できない() {
        Long ownerId = createUser();
        Long otherUserId = createUser();

        Schedule schedule = createSchedule(ownerId);
        Long id = scheduleRepository.save(schedule);

        scheduleRepository.deleteById(id, otherUserId);

        Schedule unchanged = scheduleRepository
                .findByIdAndUserId(id, ownerId)
                .stream()
                .findFirst()
                .orElseThrow();

        assertNull(unchanged.getDiscardedAt());
    }

    private record LocalDateTimeValue(boolean exists) {}
}
