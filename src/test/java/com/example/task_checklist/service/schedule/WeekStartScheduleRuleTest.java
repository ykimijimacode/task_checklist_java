package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.task_checklist.holiday.BusinessCalendarHolidayService;
import com.example.task_checklist.holiday.HolidayService;

class WeekStartScheduleRuleTest {

    private final HolidayService holidayService = new BusinessCalendarHolidayService();

    @Test
    void 週の始まりを祝日を避けて返す() {

        WeekStartScheduleRule rule = new WeekStartScheduleRule(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1),
                holidayService);

        assertEquals(List.of(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 13), LocalDate.of(2026, 1, 19),
                LocalDate.of(2026, 1, 26)), rule.dates());
    }

    @Test
    void 祝日サービスがnullの場合は月曜日を返す() {

        WeekStartScheduleRule rule = new WeekStartScheduleRule(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 26),
                null
        );

        assertEquals(
                List.of(
                        LocalDate.of(2026, 1, 5),
                        LocalDate.of(2026, 1, 12),
                        LocalDate.of(2026, 1, 19),
                        LocalDate.of(2026, 1, 26)
                ),
                rule.dates()
        );
    }

    @Test
    void 開始日が月曜日より後の場合は翌週の月曜日から返す() {

        WeekStartScheduleRule rule = new WeekStartScheduleRule(
                LocalDate.of(2026, 1, 7),
                LocalDate.of(2026, 1, 26),
                null
        );

        assertEquals(
                List.of(
                        LocalDate.of(2026, 1, 12),
                        LocalDate.of(2026, 1, 19),
                        LocalDate.of(2026, 1, 26)
                ),
                rule.dates()
        );
    }

    @Test
    void 終了日までに次の週の開始日がなければ最初の週だけ返す() {

        WeekStartScheduleRule rule = new WeekStartScheduleRule(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 11),
                null
        );

        assertEquals(
                List.of(LocalDate.of(2026, 1, 5)),
                rule.dates()
        );
    }
}