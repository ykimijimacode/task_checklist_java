package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class DailyScheduleRuleTest {

    @Test
    void startDateからendDateまでの日付を返す() {

        DailyScheduleRule rule = new DailyScheduleRule(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 7));

        assertEquals(List.of(LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 3),
                LocalDate.of(2026, 1, 4), LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 6), LocalDate.of(2026, 1, 7)),
                rule.dates());
    }

    @Test
    void startDateとendDateが同じ場合はその日だけ返す() {

        LocalDate date = LocalDate.of(2026, 1, 1);

        DailyScheduleRule rule = new DailyScheduleRule(
                date,
                date);

        assertEquals(List.of(date), rule.dates());
    }

    @Test
    void 開始日がnullの場合は例外を投げる() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new DailyScheduleRule(
                        null,
                        LocalDate.of(2026, 1, 7)));
    }

    @Test
    void 終了日がnullの場合は例外を投げる() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new DailyScheduleRule(
                        LocalDate.of(2026, 1, 1),
                        null));
    }

    @Test
    void 終了日が開始日より前の場合は例外を投げる() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new DailyScheduleRule(
                        LocalDate.of(2026, 1, 7),
                        LocalDate.of(2026, 1, 1)));
    }
}