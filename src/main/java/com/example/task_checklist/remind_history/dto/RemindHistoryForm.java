package com.example.task_checklist.remind_history.dto;

public record RemindHistoryForm(
        String id,
        String sentAt,
        String subject,
        String body
) {
}