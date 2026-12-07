package com.example.task_checklist.service.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import com.example.task_checklist.holiday.HolidayService;

public class WeeklyScheduleRule extends BaseScheduleRule {

    private final List<Integer> cycleValue;
    private final boolean holidayCancel;

    public WeeklyScheduleRule(LocalDate startDate, LocalDate endDate, List<Integer> cycleValue, boolean holidayCancel,
            HolidayService holidayService) {

        super(startDate, endDate, holidayService);

        this.cycleValue = cycleValue;
        this.holidayCancel = holidayCancel;
    }

    @Override
    public List<LocalDate> dates() {

        return datesByCondition(date -> {

            if (!cycleValue.contains(toRubyWeekday(date))) {
                return false;
            }

            if (holidayCancel && isHoliday(date)) {
                return false;
            }

            return true;
        });
    }

    private int toRubyWeekday(LocalDate date) {

        DayOfWeek day = date.getDayOfWeek();

        return day.getValue() % 7;
    }
}