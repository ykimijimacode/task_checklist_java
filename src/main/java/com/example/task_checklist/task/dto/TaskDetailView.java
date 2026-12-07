package com.example.task_checklist.task.dto;

import lombok.Builder;

@Builder
public record TaskDetailView(
        Long id,
        String title,
        String body,
        String taskDate,
        String detailTime
) {
}