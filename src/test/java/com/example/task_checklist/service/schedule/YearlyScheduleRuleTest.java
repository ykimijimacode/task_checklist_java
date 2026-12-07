package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class YearlyScheduleRuleTest {

    @Test
    void startDateから1年ごとの日付を返す() {

        YearlyScheduleRule rule = new YearlyScheduleRule(LocalDate.of(2026, 1, 1), LocalDate.of(2029, 5, 7));

        assertEquals(List.of(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1), LocalDate.of(2028, 1, 1),
                LocalDate.of(2029, 1, 1)), rule.dates());
    }

    @Test
    void 開始日と終了日が同じ場合はその日だけ返す() {

        YearlyScheduleRule rule = new YearlyScheduleRule(
                LocalDate.of(2026, 5, 10),
                LocalDate.of(2026, 5, 10)
        );

        assertEquals(
                List.of(LocalDate.of(2026, 5, 10)),
                rule.dates()
        );
    }

    @Test
    void 終了日が次の年次日付より前なら開始日だけ返す() {

        YearlyScheduleRule rule = new YearlyScheduleRule(
                LocalDate.of(2026, 5, 10),
                LocalDate.of(2027, 5, 9)
        );

        assertEquals(
                List.of(LocalDate.of(2026, 5, 10)),
                rule.dates()
        );
    }

    @Test
    void うるう日を開始日にした場合は元の日付を基準に繰り返す() {

        YearlyScheduleRule rule = new YearlyScheduleRule(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2028, 3, 1)
        );

        assertEquals(
                List.of(
                        LocalDate.of(2024, 2, 29),
                        LocalDate.of(2025, 2, 28),
                        LocalDate.of(2026, 2, 28),
                        LocalDate.of(2027, 2, 28),
                        LocalDate.of(2028, 2, 29)
                ),
                rule.dates()
        );
    }
}