package com.example.task_checklist.user;

import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class User {

    private Long id;
    private String name;
    private String email;
    private String passwordDigest;
    private String role;

    @Builder.Default
    private Integer remindMinutesAgo = 0;

    @Builder.Default
    private Boolean remindEnabled = true;

    private LocalTime bulkRemindTime;

    @Builder.Default
    private Boolean bulkRemindEnabled = false;

    private LocalDateTime lastRemindedAt;
}