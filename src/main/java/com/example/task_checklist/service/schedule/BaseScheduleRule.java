package com.example.task_checklist.service.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.example.task_checklist.holiday.HolidayService;

public abstract class BaseScheduleRule implements ScheduleRule {

    protected final LocalDate startDate;
    protected final LocalDate endDate;
    protected final HolidayService holidayService;

    protected BaseScheduleRule(LocalDate startDate, LocalDate endDate, HolidayService holidayService) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("開始日と終了日は必須です");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("終了日は開始日以降にしてください");
        }

        this.startDate = startDate;
        this.endDate = endDate;
        this.holidayService = holidayService;
    }

    /**
     * 開始日と終了日を含む日付範囲を返す。
     */
    protected Stream<LocalDate> dateRange() {
        return startDate.datesUntil(endDate.plusDays(1));
    }

    /**
     * 条件に一致する日付だけを返す。
     */
    protected List<LocalDate> datesByCondition(Predicate<LocalDate> condition) {

        return dateRange().filter(condition).toList();
    }

    /**
     * 土日かどうか。
     */
    protected boolean isWeekend(LocalDate date) {

        DayOfWeek day = date.getDayOfWeek();

        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    /**
     * 祝日かどうか。
     */
    protected boolean isHoliday(LocalDate date) {

        return holidayService != null && holidayService.isHoliday(date);
    }
}