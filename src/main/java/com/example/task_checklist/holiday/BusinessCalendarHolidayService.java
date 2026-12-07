package com.example.task_checklist.holiday;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;

import one.cafebabe.businesscalendar4j.BusinessCalendar;
import one.cafebabe.businesscalendar4j.Holiday;

@Service
public class BusinessCalendarHolidayService implements HolidayService {

    private final BusinessCalendar calendar;

    public BusinessCalendarHolidayService() {

        this.calendar = BusinessCalendar.newBuilder().holiday(BusinessCalendar.JAPAN.PUBLIC_HOLIDAYS).build();
    }

    @Override
    public boolean isHoliday(LocalDate date) {

        return calendar.isHoliday(date);
    }

    @Override
    public List<LocalDate> getHolidays(LocalDate date) {

        YearMonth currentMonth = YearMonth.from(date);

        LocalDate startDate = currentMonth.minusYears(10).atDay(1);

        LocalDate endDate = currentMonth.plusYears(10).atEndOfMonth();

        return calendar.getHolidaysBetween(startDate, endDate).stream().map(Holiday::date).distinct().sorted().toList();
    }
}