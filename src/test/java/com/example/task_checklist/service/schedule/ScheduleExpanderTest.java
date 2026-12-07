
package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.task_checklist.schedule.CycleType;
import com.example.task_checklist.schedule.ScheduleExpandResult;
import com.example.task_checklist.schedule.ScheduleService;
import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.task.dto.TaskForm;

@ExtendWith(MockitoExtension.class)
class ScheduleExpanderTest {

    @Mock
    private ScheduleService scheduleService;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private ScheduleExpander scheduleExpander;

    private static final Long USER_ID = 1L;
    private static final Long SCHEDULE_ID = 10L;

    private final LocalDate date1 = LocalDate.of(2026, 1, 1);
    private final LocalDate date2 = LocalDate.of(2026, 1, 2);
    private final LocalDate date3 = LocalDate.of(2026, 1, 3);
    private final LocalDate date4 = LocalDate.of(2026, 1, 4);

    private Schedule createScheduleParams() {
        return Schedule.builder()
                .cycleType(CycleType.DAILY.getValue())
                .cycleValue(new String[0])
                .startDate(date1)
                .endDate(date3)
                .holidayCancel(false)
                .build();
    }

    private Schedule createSavedSchedule() {
        return Schedule.builder()
                .id(SCHEDULE_ID)
                .userId(USER_ID)
                .cycleType(CycleType.DAILY.getValue())
                .cycleValue(new String[0])
                .startDate(date1)
                .endDate(date3)
                .holidayCancel(false)
                .build();
    }

    private TaskForm createTaskForm() {
        TaskForm form = new TaskForm();
        form.setTitle("test task");
        form.setBody("body");
        form.setStartTime(LocalTime.of(9, 0));
        form.setDueTime(LocalTime.of(18, 0));
        form.setRemindEnabled(false);
        form.setRemindMinutesBefore(0);
        return form;
    }

    private Task createTask(Long id, LocalDate date) {
        return Task.builder()
                .id(id)
                .userId(USER_ID)
                .scheduleId(SCHEDULE_ID)
                .taskDate(date)
                .title("old title")
                .body("old body")
                .completed(false)
                .remindEnabled(false)
                .build();
    }

    private ScheduleRule createRule(List<LocalDate> dates) {
        return () -> dates;
    }

    // --------------------------------------------------
    // 新規スケジュール作成
    // --------------------------------------------------

    @Test
    void expand_新規スケジュールとTaskを作成する() {
        Schedule scheduleParams = createScheduleParams();
        Schedule savedSchedule = createSavedSchedule();
        TaskForm taskForm = createTaskForm();

        List<LocalDate> dates = List.of(date1, date2, date3);

        when(scheduleService.upsert(scheduleParams, USER_ID))
                .thenReturn(savedSchedule);

        try (MockedStatic<ScheduleRuleFactory> factory =
                     mockStatic(ScheduleRuleFactory.class)) {

            factory.when(() -> ScheduleRuleFactory.build(
                    eq(CycleType.DAILY),
                    eq(date1),
                    eq(date3),
                    eq(List.of()),
                    eq(false),
                    any()
            )).thenReturn(createRule(dates));

            doAnswer(invocation -> {
                Task task = invocation.getArgument(0);
                task.setId(100L + dates.indexOf(task.getTaskDate()));
                return task.getId();
            }).when(taskRepository).save(any(Task.class));

            ScheduleExpandResult result = scheduleExpander.expand(
                    USER_ID, scheduleParams, taskForm, null
            );

            assertSame(savedSchedule, result.schedule());
            assertEquals(3, result.tasks().size());

            assertEquals(
                    dates,
                    result.tasks().stream().map(Task::getTaskDate).toList()
            );

            for (Task task : result.tasks()) {
                assertEquals(USER_ID, task.getUserId());
                assertEquals(SCHEDULE_ID, task.getScheduleId());
                assertEquals("test task", task.getTitle());
                assertEquals("body", task.getBody());
                assertFalse(task.getCompleted());
            }

            verify(taskRepository, times(3)).save(any(Task.class));
            verify(taskRepository, never()).update(any());
            verify(taskRepository, never()).deleteById(any(), any());
            verify(taskRepository, never())
                    .findByScheduleIdAndUserId(any(), any());
        }
    }

    // --------------------------------------------------
    // 既存スケジュールの更新
    // --------------------------------------------------

    @Test
    void expand_既存Taskを削除更新新規作成する() {
        Schedule scheduleParams = createScheduleParams();
        scheduleParams.setId(SCHEDULE_ID);

        Schedule savedSchedule = createSavedSchedule();
        TaskForm taskForm = createTaskForm();
        taskForm.setTitle("updated title");

        Task task1 = createTask(1L, date1);
        Task task2 = createTask(2L, date2);
        Task task3 = createTask(3L, date3);

        List<Task> existingTasks = List.of(task1, task2, task3);
        List<LocalDate> dates = List.of(date1, date3, date4);

        when(scheduleService.upsert(scheduleParams, USER_ID))
                .thenReturn(savedSchedule);

        when(taskRepository.findByScheduleIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(existingTasks);

        try (MockedStatic<ScheduleRuleFactory> factory =
                     mockStatic(ScheduleRuleFactory.class)) {

            factory.when(() -> ScheduleRuleFactory.build(
                    eq(CycleType.DAILY),
                    eq(date1),
                    eq(date3),
                    eq(List.of()),
                    eq(false),
                    any()
            )).thenReturn(createRule(dates));

            doAnswer(invocation -> {
                Task task = invocation.getArgument(0);
                task.setId(4L);
                return 4L;
            }).when(taskRepository).save(any(Task.class));

            ScheduleExpandResult result = scheduleExpander.expand(
                    USER_ID, scheduleParams, taskForm, task1
            );

            assertSame(savedSchedule, result.schedule());
            assertEquals(3, result.tasks().size());

            // 1月2日のタスクは削除
            verify(taskRepository).deleteById(2L, USER_ID);

            // 1月1日・1月3日のタスクは更新
            verify(taskRepository, times(2)).update(any(Task.class));

            // 1月4日のタスクは新規作成
            verify(taskRepository).save(any(Task.class));

            assertEquals("updated title", task1.getTitle());
            assertEquals("updated title", task3.getTitle());

            assertEquals(
                    List.of(date1, date3, date4),
                    result.tasks().stream().map(Task::getTaskDate).toList()
            );
        }
    }

    // --------------------------------------------------
    // baseTaskあり・schedule未設定
    // --------------------------------------------------

    @Test
    void expand_schedule未設定のbaseTaskを含めて展開する() {
        Schedule scheduleParams = createScheduleParams();
        Schedule savedSchedule = createSavedSchedule();
        TaskForm taskForm = createTaskForm();

        Task baseTask = Task.builder()
                .id(20L)
                .userId(USER_ID)
                .scheduleId(null)
                .taskDate(date1)
                .title("old title")
                .body("old body")
                .completed(false)
                .remindEnabled(false)
                .build();

        List<LocalDate> dates = List.of(date1, date2);

        when(scheduleService.upsert(scheduleParams, USER_ID))
                .thenReturn(savedSchedule);

        try (MockedStatic<ScheduleRuleFactory> factory =
                     mockStatic(ScheduleRuleFactory.class)) {

            factory.when(() -> ScheduleRuleFactory.build(
                    eq(CycleType.DAILY),
                    eq(date1),
                    eq(date3),
                    eq(List.of()),
                    eq(false),
                    any()
            )).thenReturn(createRule(dates));

            doAnswer(invocation -> {
                Task task = invocation.getArgument(0);
                task.setId(21L);
                return 21L;
            }).when(taskRepository).save(any(Task.class));

            ScheduleExpandResult result = scheduleExpander.expand(
                    USER_ID, scheduleParams, taskForm, baseTask
            );

            assertEquals(2, result.tasks().size());

            assertSame(baseTask, result.tasks().get(0));
            assertEquals(SCHEDULE_ID, baseTask.getScheduleId());
            assertEquals("test task", baseTask.getTitle());

            verify(taskRepository).update(baseTask);
            verify(taskRepository).save(any(Task.class));

            verify(taskRepository, never())
                    .findByScheduleIdAndUserId(any(), any());
        }
    }

    // --------------------------------------------------
    // 既存スケジュールがあるbaseTask
    // --------------------------------------------------

    @Test
    void expand_schedule設定済みのbaseTaskなら関連Taskを取得する() {
        Schedule scheduleParams = createScheduleParams();
        scheduleParams.setId(SCHEDULE_ID);

        Schedule savedSchedule = createSavedSchedule();
        TaskForm taskForm = createTaskForm();

        Task baseTask = createTask(1L, date1);
        List<Task> existingTasks = List.of(baseTask);
        List<LocalDate> dates = List.of(date1);

        when(scheduleService.upsert(scheduleParams, USER_ID))
                .thenReturn(savedSchedule);

        when(taskRepository.findByScheduleIdAndUserId(SCHEDULE_ID, USER_ID))
                .thenReturn(existingTasks);

        try (MockedStatic<ScheduleRuleFactory> factory =
                     mockStatic(ScheduleRuleFactory.class)) {

            factory.when(() -> ScheduleRuleFactory.build(
                    eq(CycleType.DAILY),
                    eq(date1),
                    eq(date3),
                    eq(List.of()),
                    eq(false),
                    any()
            )).thenReturn(createRule(dates));

            ScheduleExpandResult result = scheduleExpander.expand(
                    USER_ID, scheduleParams, taskForm, baseTask
            );

            assertEquals(1, result.tasks().size());
            assertSame(baseTask, result.tasks().get(0));

            verify(taskRepository).findByScheduleIdAndUserId(
                    SCHEDULE_ID, USER_ID
            );
            verify(taskRepository).update(baseTask);
            verify(taskRepository, never()).save(any());
        }
    }
}
