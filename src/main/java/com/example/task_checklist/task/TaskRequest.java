package com.example.task_checklist.task;

import com.example.task_checklist.schedule.dto.ScheduleForm;
import com.example.task_checklist.task.dto.TaskForm;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskRequest {

    @Valid
    private TaskForm task;
    private ScheduleForm schedule;
}