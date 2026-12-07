package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.task_checklist.holiday.BusinessCalendarHolidayService;
import com.example.task_checklist.holiday.HolidayService;

class WeekdaysScheduleRuleTest {

    private final HolidayService holidayService = new BusinessCalendarHolidayService();

    @Test
    void 土日祝日を除いた平日を返す() {

        WeekdaysScheduleRule rule = new WeekdaysScheduleRule(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 15),
                holidayService);

        assertEquals(List.of(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 6),
                LocalDate.of(2026, 1, 7), LocalDate.of(2026, 1, 8), LocalDate.of(2026, 1, 9), LocalDate.of(2026, 1, 13),
                LocalDate.of(2026, 1, 14), LocalDate.of(2026, 1, 15)), rule.dates());
    }

    @Test
    void holidayServiceがnullの場合も土日を除外する() {

        WeekdaysScheduleRule rule = new WeekdaysScheduleRule(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 11), null);

        assertEquals(List.of(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 6), LocalDate.of(2026, 1, 7),
                LocalDate.of(2026, 1, 8), LocalDate.of(2026, 1, 9)), rule.dates());
    }

    @Test
    void 期間内が土日だけの場合は空リストを返す() {

        WeekdaysScheduleRule rule = new WeekdaysScheduleRule(LocalDate.of(2026, 1, 3), LocalDate.of(2026, 1, 4), null);

        assertEquals(List.of(), rule.dates());
    }

    @Test
    void 開始日と終了日が平日の場合は両方含む() {

        WeekdaysScheduleRule rule = new WeekdaysScheduleRule(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 7), null);

        assertEquals(List.of(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 6), LocalDate.of(2026, 1, 7)),
                rule.dates());
    }

}