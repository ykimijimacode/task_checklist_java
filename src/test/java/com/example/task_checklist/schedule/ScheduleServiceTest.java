package com.example.task_checklist.schedule;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.task.dto.TaskForm;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private ScheduleService scheduleService;

    @Spy
    private Clock clock = Clock.fixed(
            Instant.parse("2026-11-01T00:00:00+09:00"),
            ZoneId.of("Asia/Tokyo")
    );

    private static final Long USER_ID = 1L;
    private static final Long SCHEDULE_ID = 10L;

    private Schedule createSchedule() {
        return Schedule.builder()
                .id(SCHEDULE_ID)
                .userId(USER_ID)
                .cycleType(0)
                .cycleValue(null)
                .startDate(LocalDate.of(2026, 11, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .holidayCancel(false)
                .build();
    }

    private TaskForm createTaskForm() {
        TaskForm form = new TaskForm();
        form.setTitle("テストタスク");
        form.setBody("テスト内容");
        form.setTaskDate(LocalDate.of(2026, 11, 23));
        form.setStartTime(LocalTime.of(9, 0));
        form.setDueTime(LocalTime.of(18, 0));
        form.setRemindEnabled(false);
        return form;
    }

    // --------------------------------------------------
    // findByIdAndUserId
    // --------------------------------------------------

    @Test
    void findByIdAndUserId_Repositoryの検索結果を返す() {
        Schedule schedule = createSchedule();
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(schedule));

        List<Schedule> result =
                scheduleService.findByIdAndUserId(SCHEDULE_ID, USER_ID);

        assertEquals(1, result.size());
        assertSame(schedule, result.get(0));

        verify(scheduleRepository).findByIdAndUserId(SCHEDULE_ID, USER_ID);
    }

    // --------------------------------------------------
    // upsert
    // --------------------------------------------------

    @Test
    void upsert_IDがnullなら新規登録する() {
        Schedule schedule = createSchedule();
        schedule.setId(null);
        schedule.setCycleValue(new String[] { "1", "", null, "3", " " });

        Schedule result = scheduleService.upsert(schedule, USER_ID);

        assertSame(schedule, result);
        assertEquals(USER_ID, schedule.getUserId());
        assertArrayEquals(
                new String[] { "1", "3" },
                schedule.getCycleValue()
        );

        verify(scheduleRepository).save(schedule);
        verify(scheduleRepository, never()).update(any());
        verify(scheduleRepository, never())
                .findByIdAndUserId(any(), any());
    }

    @Test
    void upsert_cycleValueがnullならnullのまま登録する() {
        Schedule schedule = createSchedule();
        schedule.setId(null);
        schedule.setCycleValue(null);

        Schedule result = scheduleService.upsert(schedule, USER_ID);

        assertSame(schedule, result);
        assertNull(schedule.getCycleValue());

        verify(scheduleRepository).save(schedule);
    }

    @Test
    void upsert_IDがある場合は既存スケジュールを更新する() {
        Schedule existing = createSchedule();

        Schedule update = Schedule.builder()
                .id(SCHEDULE_ID)
                .cycleType(4)
                .cycleValue(new String[] { "1", "", "5" })
                .startDate(LocalDate.of(2026, 11, 10))
                .endDate(LocalDate.of(2027, 1, 31))
                .holidayCancel(true)
                .build();

        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(existing));

        Schedule result = scheduleService.upsert(update, USER_ID);

        assertSame(existing, result);
        assertEquals(4, existing.getCycleType());
        assertArrayEquals(
                new String[] { "1", "5" },
                existing.getCycleValue()
        );
        assertEquals(LocalDate.of(2026, 11, 10), existing.getStartDate());
        assertEquals(LocalDate.of(2027, 1, 31), existing.getEndDate());
        assertTrue(existing.getHolidayCancel());

        verify(scheduleRepository).update(existing);
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void upsert_更新対象が存在しない場合は例外() {
        Schedule update = createSchedule();

        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scheduleService.upsert(update, USER_ID)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(scheduleRepository, never()).update(any());
    }

    // --------------------------------------------------
    // detachSchedule
    // --------------------------------------------------

    @Test
    void detachSchedule_対象が存在しない場合はfalse() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of());

        boolean result = scheduleService.detachSchedule(
                USER_ID, SCHEDULE_ID, createTaskForm()
        );

        assertFalse(result);

        verifyNoInteractions(taskRepository);
        verify(scheduleRepository, never()).deleteById(any(), any());
    }

    @Test
    void detachSchedule_タスクを切り離し残存タスクがあればScheduleを削除しない() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(createSchedule()));

        when(taskRepository.existsByScheduleId(SCHEDULE_ID, USER_ID))
                .thenReturn(true);

        TaskForm taskForm = createTaskForm();

        boolean result = scheduleService.detachSchedule(
                USER_ID, SCHEDULE_ID, taskForm
        );

        assertTrue(result);

        verify(taskRepository).detachAllByScheduleId(
                SCHEDULE_ID, USER_ID, taskForm
        );
        verify(taskRepository).existsByScheduleId(SCHEDULE_ID, USER_ID);
        verify(scheduleRepository, never()).deleteById(any(), any());
    }

    @Test
    void detachSchedule_タスクが残っていなければScheduleを削除する() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(createSchedule()));

        when(taskRepository.existsByScheduleId(SCHEDULE_ID, USER_ID))
                .thenReturn(false);

        boolean result = scheduleService.detachSchedule(
                USER_ID, SCHEDULE_ID, createTaskForm()
        );

        assertTrue(result);

        verify(taskRepository).detachAllByScheduleId(
                eq(SCHEDULE_ID), eq(USER_ID), any(TaskForm.class)
        );
        verify(scheduleRepository).deleteById(SCHEDULE_ID, USER_ID);
    }

    @Test
    void detachSchedule_リマインダー無効ならremindAtをnullにする() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(createSchedule()));

        when(taskRepository.existsByScheduleId(SCHEDULE_ID, USER_ID))
                .thenReturn(true);

        TaskForm taskForm = createTaskForm();
        taskForm.setRemindEnabled(false);
        taskForm.setRemindAt(LocalDateTime.now(clock));

        scheduleService.detachSchedule(USER_ID, SCHEDULE_ID, taskForm);

        assertNull(taskForm.getRemindAt());

        verify(taskRepository).detachAllByScheduleId(
                SCHEDULE_ID, USER_ID, taskForm
        );
    }

    @Test
    void detachSchedule_期限時刻と指定分数からremindAtを計算する() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(createSchedule()));

        when(taskRepository.existsByScheduleId(SCHEDULE_ID, USER_ID))
                .thenReturn(true);

        TaskForm taskForm = createTaskForm();
        taskForm.setRemindEnabled(true);
        taskForm.setDueTime(LocalTime.of(18, 0));
        taskForm.setRemindMinutesBefore(30);

        scheduleService.detachSchedule(USER_ID, SCHEDULE_ID, taskForm);

        assertEquals(
                LocalDateTime.of(2026, 11, 23, 17, 30),
                taskForm.getRemindAt()
        );
    }

    @Test
    void detachSchedule_期限時刻がnullなら2359を使用する() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(createSchedule()));

        when(taskRepository.existsByScheduleId(SCHEDULE_ID, USER_ID))
                .thenReturn(true);

        TaskForm taskForm = createTaskForm();
        taskForm.setRemindEnabled(true);
        taskForm.setDueTime(null);
        taskForm.setRemindMinutesBefore(30);

        scheduleService.detachSchedule(USER_ID, SCHEDULE_ID, taskForm);

        assertEquals(
                LocalDateTime.of(2026, 11, 23, 23, 29),
                taskForm.getRemindAt()
        );
    }

    @Test
    void detachSchedule_リマインダー分数がnullなら0分として計算する() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(createSchedule()));

        when(taskRepository.existsByScheduleId(SCHEDULE_ID, USER_ID))
                .thenReturn(true);

        TaskForm taskForm = createTaskForm();
        taskForm.setRemindEnabled(true);
        taskForm.setDueTime(LocalTime.of(18, 0));
        taskForm.setRemindMinutesBefore(null);

        scheduleService.detachSchedule(USER_ID, SCHEDULE_ID, taskForm);

        assertEquals(
                LocalDateTime.of(2026, 11, 23, 18, 0),
                taskForm.getRemindAt()
        );
    }

    // --------------------------------------------------
    // deleteSchedule
    // --------------------------------------------------

    @Test
    void deleteSchedule_対象が存在しない場合はfalse() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of());

        boolean result = scheduleService.deleteSchedule(USER_ID, SCHEDULE_ID);

        assertFalse(result);

        verify(scheduleRepository, never()).deleteById(any(), any());
        verifyNoInteractions(taskRepository);
    }

    @Test
    void deleteSchedule_Scheduleと関連Taskを削除する() {
        when(scheduleRepository.findByIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(List.of(createSchedule()));

        boolean result = scheduleService.deleteSchedule(USER_ID, SCHEDULE_ID);

        assertTrue(result);

        verify(scheduleRepository).deleteById(SCHEDULE_ID, USER_ID);
        verify(taskRepository).deleteAllByScheduleId(SCHEDULE_ID, USER_ID);
    }
}
