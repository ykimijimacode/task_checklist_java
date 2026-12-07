package com.example.task_checklist.service.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.task_checklist.holiday.HolidayService;

public class WeekEndScheduleRule extends BaseScheduleRule {

	public WeekEndScheduleRule(LocalDate startDate, LocalDate endDate, HolidayService holidayService) {

		super(startDate, endDate, holidayService);
	}

	@Override
	public List<LocalDate> dates() {

		List<LocalDate> weeks = new ArrayList<>();

		LocalDate current = businessWeekEnd(startDate);

		if (current.isBefore(startDate)) {
			current = businessWeekEnd(current.plusWeeks(1));
		}

		while (!current.isAfter(endDate)) {
			weeks.add(businessWeekEnd(current));
			current = current.plusWeeks(1);
		}

		return weeks;
	}

	private LocalDate businessWeekEnd(LocalDate date) {

		LocalDate day = date.with(DayOfWeek.MONDAY).plusDays(4);

		while (isHoliday(day)) {
			day = day.minusDays(1);
		}

		return day;
	}
}