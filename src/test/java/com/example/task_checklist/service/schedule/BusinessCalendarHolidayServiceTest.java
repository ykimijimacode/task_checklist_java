package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.example.task_checklist.holiday.BusinessCalendarHolidayService;
import com.example.task_checklist.holiday.HolidayService;

class BusinessCalendarHolidayServiceTest {

	private final HolidayService holidayService = new BusinessCalendarHolidayService();

	@Test
	void 元日は祝日として判定される() {

		assertTrue(holidayService.isHoliday(LocalDate.of(2026, 1, 1)));
	}

	@Test
	void 通常の平日は祝日ではない() {

		assertFalse(holidayService.isHoliday(LocalDate.of(2026, 1, 5)));
	}

	@Test
	void 春分の日は祝日として判定される() {

		assertTrue(holidayService.isHoliday(LocalDate.of(2026, 3, 20)));
	}
}