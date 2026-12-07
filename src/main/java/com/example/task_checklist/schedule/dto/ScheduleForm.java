package com.example.task_checklist.schedule.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@ValidSchedule
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleForm {

    private Long id;

    private String cycleType;
    private String[] cycleValue;

    private LocalDate startDate;
    private LocalDate endDate;

    private Boolean holidayCancel;
}