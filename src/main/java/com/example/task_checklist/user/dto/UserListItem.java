package com.example.task_checklist.user.dto;

public record UserListItem(
        Long id,
        String name,
        String email,
        String role
) {
}