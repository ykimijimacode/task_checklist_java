package com.example.task_checklist.schedule.dto;

import org.springframework.stereotype.Component;

import com.example.task_checklist.schedule.CycleType;

@Component
public class ScheduleMapper {

    public Schedule toEntity(ScheduleForm form) {
        return Schedule.builder()
                .id(form.getId())
                .cycleType(CycleType.fromName(form.getCycleType()).getValue())
                .cycleValue(form.getCycleValue())
                .startDate(form.getStartDate())
                .endDate(form.getEndDate())
                .holidayCancel(form.getHolidayCancel())
                .build();
    }

    public ScheduleForm toForm(Schedule schedule) {
        return ScheduleForm.builder()
                .id(schedule.getId())
                .cycleType(CycleType.fromValue(schedule.getCycleType()).getName())
                .cycleValue(schedule.getCycleValue())
                .startDate(schedule.getStartDate())
                .endDate(schedule.getEndDate())
                .holidayCancel(schedule.getHolidayCancel())
                .build();
    }
}