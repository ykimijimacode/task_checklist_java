package com.example.task_checklist.schedule;

import java.util.List;

import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.task.Task;

public record ScheduleExpandResult(Schedule schedule, List<Task> tasks) {
}