package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.task_checklist.holiday.BusinessCalendarHolidayService;
import com.example.task_checklist.holiday.HolidayService;
import com.example.task_checklist.schedule.CycleType;

class ScheduleRuleFactoryTest {

    private final HolidayService holidayService = new BusinessCalendarHolidayService();

    @Test
    void dailyを指定するとDailyScheduleRuleを返す() {

        ScheduleRule rule = ScheduleRuleFactory.build(CycleType.DAILY, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 7), List.of(), false, null);

        assertInstanceOf(DailyScheduleRule.class, rule);
    }

    @Test
    void weekdaysを指定するとWeekdaysScheduleRuleを返す() {

        ScheduleRule rule = ScheduleRuleFactory.build(CycleType.WEEKDAYS, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31), List.of(), false, holidayService);

        assertInstanceOf(WeekdaysScheduleRule.class, rule);
    }

    @Test
    void weekStartを指定するとWeekStartScheduleRuleを返す() {

        ScheduleRule rule = ScheduleRuleFactory.build(CycleType.WEEK_START, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31), List.of(), false, holidayService);

        assertInstanceOf(WeekStartScheduleRule.class, rule);
    }

    @Test
    void weekEndを指定するとWeekEndScheduleRuleを返す() {

        ScheduleRule rule = ScheduleRuleFactory.build(CycleType.WEEK_END, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31), List.of(), false, holidayService);

        assertInstanceOf(WeekEndScheduleRule.class, rule);
    }

    @Test
    void weeklyを指定するとWeeklyScheduleRuleを返す() {

        ScheduleRule rule = ScheduleRuleFactory.build(CycleType.WEEKLY, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 15), List.of(0, 2, 4, 6), false, holidayService);

        assertInstanceOf(WeeklyScheduleRule.class, rule);
    }

    @Test
    void monthlyを指定するとMonthlyScheduleRuleを返す() {

        ScheduleRule rule = ScheduleRuleFactory.build(CycleType.MONTHLY, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31), List.of(), false, null);

        assertInstanceOf(MonthlyScheduleRule.class, rule);
    }

    @Test
    void yearlyを指定するとYearlyScheduleRuleを返す() {

        ScheduleRule rule = ScheduleRuleFactory.build(CycleType.YEARLY, LocalDate.of(2026, 1, 1),
                LocalDate.of(2030, 12, 31), List.of(), false, null);

        assertInstanceOf(YearlyScheduleRule.class, rule);
    }
}