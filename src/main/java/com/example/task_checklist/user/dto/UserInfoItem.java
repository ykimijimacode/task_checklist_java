package com.example.task_checklist.user.dto;

public record UserInfoItem(
        Long id,
        String name,
        String email,
        String role,
        Integer remindMinutesAgo,
        Boolean remindEnabled,
        String bulkRemindTime,
        Boolean bulkRemindEnabled
) {
}