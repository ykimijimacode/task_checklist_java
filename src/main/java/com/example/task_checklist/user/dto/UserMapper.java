package com.example.task_checklist.user.dto;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Component;

import com.example.task_checklist.user.User;

@Component
public class UserMapper {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");


    public UserForm toForm(User user) {
        return UserForm.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    public UserListItem toListItem(User user) {
        return new UserListItem(
                user.getId(),
                user.getName(),
                user.getEmail(),
                toRoleDisplay(user.getRole())
        );
    }

    public List<UserListItem> toListItems(List<User> users) {
        return users.stream()
                .map(this::toListItem)
                .toList();
    }

    public UserInfoItem toInfoItem(User user) {
        return new UserInfoItem(
                user.getId(),
                user.getName(),
                user.getEmail(),
                toRoleDisplay(user.getRole()),
                user.getRemindMinutesAgo(),
                user.getRemindEnabled(),
                toBulkRemindTimeDisplay(user.getBulkRemindTime()),
                user.getBulkRemindEnabled()
        );
    }

    public UserEditForm toEditForm(User user) {
        return UserEditForm.builder()
                .name(user.getName())
                .remindMinutesAgo(user.getRemindMinutesAgo())
                .remindEnabled(user.getRemindEnabled())
                .bulkRemindTime(user.getBulkRemindTime())
                .bulkRemindEnabled(user.getBulkRemindEnabled())
                .build();
    }

    private String toRoleDisplay(String role) {
        return "admin".equals(role) ? "管理者" : "ユーザー";
    }

    private String toBulkRemindTimeDisplay(LocalTime bulkRemindTime) {
        return bulkRemindTime != null ? bulkRemindTime.format(TIME_FORMATTER) : "";
    }

}