package com.example.task_checklist.service.schedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.task_checklist.holiday.HolidayService;

public class WeekStartScheduleRule extends BaseScheduleRule {

	public WeekStartScheduleRule(LocalDate startDate, LocalDate endDate, HolidayService holidayService) {

		super(startDate, endDate, holidayService);
	}

	@Override
	public List<LocalDate> dates() {

		List<LocalDate> weeks = new ArrayList<>();

		LocalDate current = businessWeekStart(startDate);

		if (current.isBefore(startDate)) {
			current = businessWeekStart(current.plusWeeks(1));
		}

		while (!current.isAfter(endDate)) {
			weeks.add(businessWeekStart(current));
			current = current.plusWeeks(1);
		}

		return weeks;
	}

	private LocalDate businessWeekStart(LocalDate date) {

		LocalDate day = date.with(java.time.DayOfWeek.MONDAY);

		while (isHoliday(day)) {
			day = day.plusDays(1);
		}

		return day;
	}
}