package com.example.task_checklist.schedule.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Schedule {

    private Long id;
    private Long userId;

    private Integer cycleType;
    private String[] cycleValue;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean holidayCancel;

    private LocalDateTime discardedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
