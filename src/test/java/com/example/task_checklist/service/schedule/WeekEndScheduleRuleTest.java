package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.task_checklist.holiday.BusinessCalendarHolidayService;
import com.example.task_checklist.holiday.HolidayService;

class WeekEndScheduleRuleTest {

    private final HolidayService holidayService = new BusinessCalendarHolidayService();

    @Test
    void 週の終わりを祝日を避けて返す() {

        WeekEndScheduleRule rule = new WeekEndScheduleRule(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1),
                holidayService);

        assertEquals(List.of(LocalDate.of(2026, 3, 6), LocalDate.of(2026, 3, 13), LocalDate.of(2026, 3, 19),
                LocalDate.of(2026, 3, 27)), rule.dates());
    }

    @Test
    void 祝日サービスがnullの場合は金曜日を返す() {

        WeekEndScheduleRule rule = new WeekEndScheduleRule(
                LocalDate.of(2026, 3, 2),
                LocalDate.of(2026, 3, 27),
                null
        );

        assertEquals(
                List.of(
                        LocalDate.of(2026, 3, 6),
                        LocalDate.of(2026, 3, 13),
                        LocalDate.of(2026, 3, 20),
                        LocalDate.of(2026, 3, 27)
                ),
                rule.dates()
        );
    }

    @Test
    void 開始日が金曜日より後の場合は翌週の金曜日から返す() {

        WeekEndScheduleRule rule = new WeekEndScheduleRule(
                LocalDate.of(2026, 3, 7),
                LocalDate.of(2026, 3, 27),
                null
        );

        assertEquals(
                List.of(
                        LocalDate.of(2026, 3, 13),
                        LocalDate.of(2026, 3, 20),
                        LocalDate.of(2026, 3, 27)
                ),
                rule.dates()
        );
    }

    @Test
    void 終了日までに次の週の終わりがなければ最初の週だけ返す() {

        WeekEndScheduleRule rule = new WeekEndScheduleRule(
                LocalDate.of(2026, 3, 2),
                LocalDate.of(2026, 3, 12),
                null
        );

        assertEquals(
                List.of(LocalDate.of(2026, 3, 6)),
                rule.dates()
        );
    }
}