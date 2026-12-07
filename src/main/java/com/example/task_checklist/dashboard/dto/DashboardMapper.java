package com.example.task_checklist.dashboard.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Component;

import com.example.task_checklist.task.Task;

@Component
public class DashboardMapper {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");

    public List<DashboardTaskItem> toTaskItems(
            List<Task> tasks, LocalDate today, LocalDateTime now) {

        return tasks.stream()
                .map(task -> toTaskItem(task, today, now))
                .toList();
    }

    private DashboardTaskItem toTaskItem(
            Task task, LocalDate today, LocalDateTime now) {

        LocalDateTime dueDateTime = task.getDueTime() == null
                ? null
                : LocalDateTime.of(task.getTaskDate(), task.getDueTime());

        boolean isOverdue = dueDateTime != null
                && dueDateTime.isBefore(now);

        String dueTime = task.getDueTime() == null
                ? null
                : task.getDueTime().format(TIME_FORMATTER);

        String daysOverdue = ChronoUnit.DAYS.between(
                task.getTaskDate(), today) + "日前";

        return new DashboardTaskItem(
                String.valueOf(task.getId()),
                task.getTitle(),
                dueTime,
                isOverdue,
                daysOverdue
        );
    }
}