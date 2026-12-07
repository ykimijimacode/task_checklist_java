package com.example.task_checklist.dashboard.dto;

public record DashboardTaskItem(
        String id,
        String title,
        String dueTime,
        boolean isOverdue,
        String daysOverdue
) {
}