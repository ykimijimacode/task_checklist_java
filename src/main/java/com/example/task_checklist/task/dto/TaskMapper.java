package com.example.task_checklist.task.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.example.task_checklist.task.Task;

@Component
public class TaskMapper {

    private static final ZoneId TOKYO_ZONE = ZoneId.of("Asia/Tokyo");

    public TaskListItem toListItem(Task task) {
        return TaskListItem.builder().id(task.getId()).title(task.getTitle()).taskDate(task.getTaskDate())
                .startTime(formatTime(task.getStartTime())).dueTime(formatTime(task.getDueTime()))
                .completed(task.getCompleted()).build();
    }

    public TaskDetailView toDetailItem(Task task) {
        String detailTime = task.getStartTime() == null ? ""
                : formatTime(task.getStartTime()) + "～" + formatTime(task.getDueTime());

        return new TaskDetailView(task.getId(), task.getTitle(), task.getBody(),
                task.getTaskDate().format(DateTimeFormatter.ofPattern("yyyy年M月d日")), detailTime);
    }

    public TaskCalendarEvent toCalendarEvent(Task task) {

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

    private String formatTime(LocalTime time) {
        return time == null ? null : time.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

}