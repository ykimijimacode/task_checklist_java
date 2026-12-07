
package com.example.task_checklist.service.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class MonthlyScheduleRuleTest {

    @Test
    void startDateから1か月ごとの日付を返す() {

        MonthlyScheduleRule rule = new MonthlyScheduleRule(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 5, 7));

        assertEquals(List.of(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 5, 1)), rule.dates());
    }

    @Test
    void 月末開始の場合は開始日を基準に日付を返す() {

        MonthlyScheduleRule rule = new MonthlyScheduleRule(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 5, 31));

        assertEquals(List.of(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 2, 28), LocalDate.of(2026, 3, 31),
                LocalDate.of(2026, 4, 30), LocalDate.of(2026, 5, 31)), rule.dates());
    }

    @Test
    void うるう年の2月は29日になる() {

        MonthlyScheduleRule rule = new MonthlyScheduleRule(LocalDate.of(2024, 1, 31), LocalDate.of(2024, 3, 31));

        assertEquals(List.of(LocalDate.of(2024, 1, 31), LocalDate.of(2024, 2, 29), LocalDate.of(2024, 3, 31)),
                rule.dates());
    }

    @Test
    void 終了日を超える日付は返さない() {

        MonthlyScheduleRule rule = new MonthlyScheduleRule(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 3, 14));

        assertEquals(List.of(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 2, 15)), rule.dates());
    }

    @Test
    void 開始日と終了日が同じ場合はその日だけ返す() {

        LocalDate date = LocalDate.of(2026, 1, 31);

        MonthlyScheduleRule rule = new MonthlyScheduleRule(date, date);

        assertEquals(List.of(date), rule.dates());
    }
}
