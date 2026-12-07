package com.example.task_checklist.holiday;

import java.time.LocalDate;
import java.util.List;

public interface HolidayService {

    boolean isHoliday(LocalDate date);

    public List<LocalDate> getHolidays(LocalDate date);
}