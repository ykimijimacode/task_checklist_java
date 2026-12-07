package com.example.task_checklist.dashboard.dto;

import java.util.List;

public record DashboardView(
        List<DashboardTaskItem> todayTasks,
        List<DashboardTaskItem> overdueTasks,
        int overdueCount,
        String nextRemindTime
) {
}