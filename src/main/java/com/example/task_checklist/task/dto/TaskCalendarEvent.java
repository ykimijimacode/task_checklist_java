package com.example.task_checklist.task.dto;

import java.time.LocalTime;
import java.time.OffsetDateTime;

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
public class TaskCalendarEvent {

    private String id;
    private String title;
    private String body;

    private OffsetDateTime start;
    private OffsetDateTime end;
    private LocalTime taskStartTime;
    private LocalTime taskDueTime;

    private Boolean allDay;

    private Integer remindMinutesBefore;
    private Boolean remindEnabled;
    private OffsetDateTime remindAt;

    private Boolean completed;
    private Long scheduleId;
}
