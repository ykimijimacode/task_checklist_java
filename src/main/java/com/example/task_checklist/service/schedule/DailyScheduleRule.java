package com.example.task_checklist.service.schedule;

import java.time.LocalDate;
import java.util.List;

public class DailyScheduleRule extends BaseScheduleRule {

	public DailyScheduleRule(LocalDate startDate, LocalDate endDate) {

		super(startDate, endDate, null);
	}

	@Override
	public List<LocalDate> dates() {

		return dateRange().toList();
	}
}