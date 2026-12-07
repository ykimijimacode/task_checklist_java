package com.example.task_checklist.task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.schedule.ScheduleRepository;
import com.example.task_checklist.task.dto.TaskCalendarEvent;
import com.example.task_checklist.task.dto.TaskForm;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ScheduleRepository scheduleRepository;

    private static final ZoneId TOKYO_ZONE = ZoneId.of("Asia/Tokyo");

    public TaskService(TaskRepository taskRepository, ScheduleRepository scheduleRepository) {
        this.taskRepository = taskRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public Task findByIdAndUserId(Long id, Long userId) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<Task> findForList(Long userId, String title, Boolean completed, LocalDate dateFrom, LocalDate dateTo,
            int limit, int offset) {

        return taskRepository.findForList(userId, title, completed, dateFrom, dateTo, limit, offset);
    }

    public int countForList(Long userId, String title, Boolean completed, LocalDate dateFrom, LocalDate dateTo) {

        return taskRepository.countForList(userId, title, completed, dateFrom, dateTo);
    }

    public List<Task> findCalendarEvents(Long userId) {

        return taskRepository.findForCalendar(userId);
    }

    public TaskCalendarEvent updateTask(Long id, TaskForm form, Long userId) {

        // 更新対象のタスクを取得
        Task task = taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // フォームの値でタスクを更新
        task.setScheduleId(form.getScheduleId());
        task.setTitle(form.getTitle());
        task.setBody(form.getBody());
        task.setTaskDate(form.getTaskDate());
        task.setStartTime(form.getStartTime());
        task.setDueTime(form.getDueTime());
        task.setRemindMinutesBefore(form.getRemindMinutesBefore());
        task.setRemindEnabled(form.getRemindEnabled());
        calculateRemindAt(task);

        // DBに更新内容を保存
        taskRepository.update(task);

        // 更新後のタスクをカレンダー用DTOに変換
        return toCalendarEvent(task);
    }

    @Transactional
    public void updateCompleted(Long taskId, Long userId, boolean completed) {

        boolean updated = taskRepository.updateCompleted(taskId, userId, completed);

        if (!updated) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "タスクが見つかりません。");
        }
    }

    public void deleteTask(Long id, Long userId) {

        taskRepository.deleteById(id, userId);

    }

    public Task createTask(TaskForm form, Long userId) {

        Task task = Task.builder().userId(userId).scheduleId(form.getScheduleId()).title(form.getTitle())
                .body(form.getBody()).taskDate(form.getTaskDate()).startTime(form.getStartTime())
                .dueTime(form.getDueTime()).remindMinutesBefore(form.getRemindMinutesBefore())
                .remindEnabled(form.getRemindEnabled()).completed(false).build();

        calculateRemindAt(task);
        taskRepository.save(task);

        return task;
    }

    @Transactional
    public void detachSchedule(Long taskId, TaskForm form, Long userId) {

        // 対象タスクを取得
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new IllegalArgumentException("タスクが見つかりません"));

        // 解除前のSchedule IDを保持
        Long scheduleId = task.getScheduleId();

        // Scheduleに属していない通常タスクなら通常更新
        if (scheduleId == null) {
            updateTask(taskId, form, userId);
            return;
        }

        // Scheduleから切り離す
        task.setScheduleId(null);

        // 独立タスクとして更新
        task.setTitle(form.getTitle());
        task.setBody(form.getBody());
        task.setTaskDate(form.getTaskDate());
        task.setStartTime(form.getStartTime());
        task.setDueTime(form.getDueTime());
        task.setRemindEnabled(form.getRemindEnabled());
        task.setRemindMinutesBefore(form.getRemindMinutesBefore());
        calculateRemindAt(task);

        taskRepository.update(task);

        // Scheduleにタスクが残っていなければ論理削除
        if (!taskRepository.existsByScheduleId(scheduleId, userId)) {
            scheduleRepository.deleteById(scheduleId, userId);
        }
    }

    private TaskCalendarEvent toCalendarEvent(Task task) {

        LocalDateTime startDateTime = task.getTaskDate()
                .atTime(task.getStartTime() != null ? task.getStartTime() : LocalTime.MIDNIGHT);

        LocalDateTime endDateTime = task.getTaskDate()
                .atTime(task.getDueTime() != null ? task.getDueTime() : LocalTime.MIDNIGHT);

        return TaskCalendarEvent.builder().id(task.getId().toString()).title(task.getTitle()).body(task.getBody())
                .start(startDateTime.atZone(TOKYO_ZONE).toOffsetDateTime())
                .end(endDateTime.atZone(TOKYO_ZONE).toOffsetDateTime()).taskStartTime(task.getStartTime())
                .taskDueTime(task.getDueTime()).allDay(task.getStartTime() == null)
                .remindMinutesBefore(task.getRemindMinutesBefore()).remindEnabled(task.getRemindEnabled())
                .remindAt(task.getRemindAt() != null ? task.getRemindAt().atZone(TOKYO_ZONE).toOffsetDateTime() : null)
                .completed(task.getCompleted()).scheduleId(task.getScheduleId()).build();
    }

    private void calculateRemindAt(Task task) {

        if (!Boolean.TRUE.equals(task.getRemindEnabled())) {
            task.setRemindAt(null);
            return;
        }

        LocalTime dueTime = task.getDueTime() != null ? task.getDueTime() : LocalTime.of(23, 59);

        LocalDateTime dueDateTime = LocalDateTime.of(task.getTaskDate(), dueTime);

        int minutesBefore = task.getRemindMinutesBefore() != null ? task.getRemindMinutesBefore() : 0;

        task.setRemindAt(dueDateTime.minusMinutes(minutesBefore));
    }
}