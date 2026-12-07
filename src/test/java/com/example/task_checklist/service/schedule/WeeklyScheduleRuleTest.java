package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.task_checklist.holiday.BusinessCalendarHolidayService;
import com.example.task_checklist.holiday.HolidayService;

class WeeklyScheduleRuleTest {

    private final HolidayService holidayService = new BusinessCalendarHolidayService();

    @Test
    void cycleValueで指定した曜日を返す() {

        WeeklyScheduleRule rule = new WeeklyScheduleRule(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 15),
                List.of(0, 2, 4, 6), false, holidayService);

        assertEquals(List.of(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3), LocalDate.of(2026, 1, 4),
                LocalDate.of(2026, 1, 6), LocalDate.of(2026, 1, 8), LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 1, 11), LocalDate.of(2026, 1, 13), LocalDate.of(2026, 1, 15)), rule.dates());
    }

    @Test
    void holidayCancelがtrueの場合は祝日を除外する() {

        WeeklyScheduleRule rule = new WeeklyScheduleRule(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 26),
                List.of(1),
                true,
                holidayService
        );

        assertEquals(
                List.of(
                        LocalDate.of(2026, 1, 5),
                        LocalDate.of(2026, 1, 19),
                        LocalDate.of(2026, 1, 26)
                ),
                rule.dates()
        );
    }

    @Test
    void cycleValueが空の場合は空のリストを返す() {

        WeeklyScheduleRule rule = new WeeklyScheduleRule(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 15),
                List.of(),
                false,
                holidayService
        );

        assertEquals(List.of(), rule.dates());
    }

    @Test
    void 祝日サービスがnullの場合は指定曜日をそのまま返す() {

        WeeklyScheduleRule rule = new WeeklyScheduleRule(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 9),
                List.of(1, 3, 5),
                true,
                null
        );

        assertEquals(
                List.of(
                        LocalDate.of(2026, 1, 5),
                        LocalDate.of(2026, 1, 7),
                        LocalDate.of(2026, 1, 9)
                ),
                rule.dates()
        );
    }
}