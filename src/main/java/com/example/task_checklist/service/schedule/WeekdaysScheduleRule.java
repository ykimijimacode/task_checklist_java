package com.example.task_checklist.service.schedule;

import java.time.LocalDate;
import java.util.List;

import com.example.task_checklist.holiday.HolidayService;

public class WeekdaysScheduleRule extends BaseScheduleRule {

	public WeekdaysScheduleRule(LocalDate startDate, LocalDate endDate, HolidayService holidayService) {

		super(startDate, endDate, holidayService);
	}

	@Override
	public List<LocalDate> dates() {

		return datesByCondition(date -> !isWeekend(date) && !isHoliday(date));
	}
}