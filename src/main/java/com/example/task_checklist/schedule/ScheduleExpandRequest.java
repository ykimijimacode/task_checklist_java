package com.example.task_checklist.schedule;

import com.example.task_checklist.schedule.dto.ScheduleForm;
import com.example.task_checklist.task.dto.TaskForm;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ScheduleExpandRequest {

	private ScheduleForm schedule;

	private TaskForm task;
}