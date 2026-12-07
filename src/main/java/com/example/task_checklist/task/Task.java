package com.example.task_checklist.task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    private Long id;
    private Long userId;
    private Long scheduleId;

    private String title;
    private String body;

    private LocalDate taskDate;
    private LocalTime startTime;
    private LocalTime dueTime;

    private Integer remindMinutesBefore;
    private Boolean remindEnabled;
    private LocalDateTime remindAt;

    private Boolean completed;
    private LocalDateTime discardedAt;
    private LocalDateTime lastRemindedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
