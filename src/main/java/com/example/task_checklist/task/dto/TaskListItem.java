package com.example.task_checklist.task.dto;

import java.time.LocalDate;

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
public class TaskListItem {

    private Long id;
    private String title;
    private LocalDate taskDate;
    private String startTime;
    private String dueTime;
    private Boolean completed;
}