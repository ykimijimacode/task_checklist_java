package com.example.task_checklist.service.schedule;

import java.util.List;
import java.time.LocalDate;

public interface ScheduleRule {

	List<LocalDate> dates();
}