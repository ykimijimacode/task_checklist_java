package com.example.task_checklist.reminder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.example.task_checklist.task.Task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskReminderTarget {

    private Long taskId;
    private Long userId;
    private String email;
    private String title;
    private LocalDate taskDate;
    private LocalTime dueTime;
    private LocalDateTime remindAt;

    public Task toTask() {
        return Task.builder().id(taskId).title(title).taskDate(taskDate).dueTime(dueTime).remindAt(remindAt).build();
    }
}