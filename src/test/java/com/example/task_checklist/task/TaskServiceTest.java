package com.example.task_checklist.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.schedule.ScheduleRepository;
import com.example.task_checklist.task.dto.TaskCalendarEvent;
import com.example.task_checklist.task.dto.TaskForm;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ScheduleRepository scheduleRepository;

    @InjectMocks
    private TaskService taskService;

    private static final Long USER_ID = 1L;

    private TaskForm createForm() {
        return TaskForm.builder()
                .title("テストタスク")
                .body("テスト内容")
                .taskDate(LocalDate.of(2026, 11, 22))
                .startTime(LocalTime.of(10, 0))
                .dueTime(LocalTime.of(12, 0))
                .remindEnabled(true)
                .remindMinutesBefore(30)
                .build();
    }

    private Task createTask() {
        return Task.builder()
                .id(1L)
                .userId(USER_ID)
                .title("変更前タスク")
                .body("")
                .taskDate(LocalDate.of(2026, 11, 22))
                .startTime(LocalTime.of(9, 0))
                .dueTime(LocalTime.of(10, 0))
                .remindEnabled(true)
                .remindMinutesBefore(15)
                .completed(false)
                .build();
    }

    private void stubSaveWithGeneratedId() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(100L);
            return 100L;
        });
    }

    @Test
    void タスク作成時にリマインド日時が計算される() {
        stubSaveWithGeneratedId();
        TaskForm form = createForm();

        Task result = taskService.createTask(form, USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());

        Task savedTask = captor.getValue();

        assertThat(savedTask.getRemindAt())
                .isEqualTo(LocalDateTime.of(2026, 11, 22, 11, 30));
        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getTitle()).isEqualTo("テストタスク");
    }

    @Test
    void リマインドが無効の場合はリマインド日時がnullになる() {
        stubSaveWithGeneratedId();
        TaskForm form = createForm();
        form.setRemindEnabled(false);

        taskService.createTask(form, USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());

        assertThat(captor.getValue().getRemindAt()).isNull();
    }

    @Test
    void 期限時刻がnullの場合は23時59分を基準にリマインド日時が計算される() {
        stubSaveWithGeneratedId();
        TaskForm form = createForm();
        form.setDueTime(null);

        taskService.createTask(form, USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());

        assertThat(captor.getValue().getRemindAt())
                .isEqualTo(LocalDateTime.of(2026, 11, 22, 23, 29));
    }

    @Test
    void タスク更新時にリマインド日時が再計算される() {
        Task task = createTask();
        TaskForm form = createForm();
        form.setDueTime(LocalTime.of(18, 0));
        form.setRemindMinutesBefore(60);

        when(taskRepository.findByIdAndUserId(1L, USER_ID))
                .thenReturn(Optional.of(task));

        TaskCalendarEvent result = taskService.updateTask(1L, form, USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).update(captor.capture());

        Task updatedTask = captor.getValue();

        assertThat(updatedTask.getRemindAt())
                .isEqualTo(LocalDateTime.of(2026, 11, 22, 17, 0));
        assertThat(updatedTask.getTitle()).isEqualTo("テストタスク");
        assertThat(updatedTask.getDueTime()).isEqualTo(LocalTime.of(18, 0));
        assertThat(result.getId()).isEqualTo("1");
    }

    @Test
    void 更新後にリマインドが無効ならリマインド日時がnullになる() {
        Task task = createTask();
        TaskForm form = createForm();
        form.setRemindEnabled(false);

        when(taskRepository.findByIdAndUserId(1L, USER_ID))
                .thenReturn(Optional.of(task));

        taskService.updateTask(1L, form, USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).update(captor.capture());

        assertThat(captor.getValue().getRemindAt()).isNull();
    }

    @Test
    void タスクが存在しない場合は更新できない() {
        when(taskRepository.findByIdAndUserId(1L, USER_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(1L, createForm(), USER_ID))
                .isInstanceOf(ResponseStatusException.class);

        verify(taskRepository, never()).update(any(Task.class));
    }

    @Test
    void スケジュールに属していないタスクは通常更新される() {
        Task task = createTask();
        task.setScheduleId(null);

        TaskForm form = createForm();

        when(taskRepository.findByIdAndUserId(1L, USER_ID))
                .thenReturn(Optional.of(task));

        taskService.detachSchedule(1L, form, USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).update(captor.capture());

        Task updatedTask = captor.getValue();

        assertThat(updatedTask.getTitle()).isEqualTo("テストタスク");
        assertThat(updatedTask.getBody()).isEqualTo("テスト内容");
        assertThat(updatedTask.getStartTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(updatedTask.getDueTime()).isEqualTo(LocalTime.of(12, 0));
        assertThat(updatedTask.getScheduleId()).isNull();

        verify(scheduleRepository, never()).deleteById(any(), any());
    }

    @Test
    void スケジュールの最後のタスクを解除するとスケジュールも論理削除される() {
        Task task = createTask();
        task.setScheduleId(10L);

        TaskForm form = createForm();

        when(taskRepository.findByIdAndUserId(1L, USER_ID))
                .thenReturn(Optional.of(task));
        when(taskRepository.existsByScheduleId(10L, USER_ID))
                .thenReturn(false);

        taskService.detachSchedule(1L, form, USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).update(captor.capture());

        Task updatedTask = captor.getValue();

        assertThat(updatedTask.getScheduleId()).isNull();
        assertThat(updatedTask.getTitle()).isEqualTo("テストタスク");
        assertThat(updatedTask.getBody()).isEqualTo("テスト内容");
        assertThat(updatedTask.getStartTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(updatedTask.getDueTime()).isEqualTo(LocalTime.of(12, 0));
        assertThat(updatedTask.getRemindAt())
                .isEqualTo(LocalDateTime.of(2026, 11, 22, 11, 30));

        verify(scheduleRepository).deleteById(10L, USER_ID);
    }

    @Test
    void スケジュールに他のタスクが残っている場合は論理削除しない() {
        Task task = createTask();
        task.setScheduleId(10L);

        when(taskRepository.findByIdAndUserId(1L, USER_ID))
                .thenReturn(Optional.of(task));
        when(taskRepository.existsByScheduleId(10L, USER_ID))
                .thenReturn(true);

        taskService.detachSchedule(1L, createForm(), USER_ID);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).update(captor.capture());

        assertThat(captor.getValue().getScheduleId()).isNull();

        verify(scheduleRepository, never()).deleteById(any(), any());
    }

    @Test
    void タスクが存在しない場合はスケジュールを解除できない() {
        when(taskRepository.findByIdAndUserId(1L, USER_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.detachSchedule(1L, createForm(), USER_ID))
                .isInstanceOf(IllegalArgumentException.class);

        verify(taskRepository, never()).update(any(Task.class));
        verify(scheduleRepository, never()).deleteById(any(), any());
    }
}
