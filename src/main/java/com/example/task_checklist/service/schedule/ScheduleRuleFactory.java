package com.example.task_checklist.service.schedule;

import java.time.LocalDate;
import java.util.List;

import com.example.task_checklist.holiday.HolidayService;
import com.example.task_checklist.schedule.CycleType;

public class ScheduleRuleFactory {

    public static ScheduleRule build(CycleType cycleType, LocalDate startDate, LocalDate endDate,
            List<Integer> cycleValue, boolean holidayCancel, HolidayService holidayService) {

        return switch (cycleType) {

        case DAILY -> new DailyScheduleRule(startDate, endDate);

        case WEEKDAYS -> new WeekdaysScheduleRule(startDate, endDate, holidayService);

        case WEEK_START -> new WeekStartScheduleRule(startDate, endDate, holidayService);

        case WEEK_END -> new WeekEndScheduleRule(startDate, endDate, holidayService);

        case WEEKLY -> new WeeklyScheduleRule(startDate, endDate, cycleValue, holidayCancel, holidayService);

        case MONTHLY -> new MonthlyScheduleRule(startDate, endDate);

        case YEARLY -> new YearlyScheduleRule(startDate, endDate);
        };
    }
}