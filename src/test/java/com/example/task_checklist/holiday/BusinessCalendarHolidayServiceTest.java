
package com.example.task_checklist.holiday;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BusinessCalendarHolidayServiceTest {

    private HolidayService holidayService;

    @BeforeEach
    void setUp() {
        holidayService = new BusinessCalendarHolidayService();
    }

    @Test
    void 祝日の場合_trueを返す() {

        LocalDate date = LocalDate.of(2026, 1, 1);

        assertThat(holidayService.isHoliday(date)).isTrue();
    }

    @Test
    void 平日の場合_falseを返す() {

        LocalDate date = LocalDate.of(2026, 1, 5);

        assertThat(holidayService.isHoliday(date)).isFalse();
    }

    @Test
    void 指定日を基準に前後10年分の祝日を取得できる() {

        LocalDate date = LocalDate.of(2026, 6, 15);

        YearMonth currentMonth = YearMonth.from(date);

        LocalDate startDate = currentMonth.minusYears(10).atDay(1);
        LocalDate endDate = currentMonth.plusYears(10).atEndOfMonth();

        List<LocalDate> holidays = holidayService.getHolidays(date);

        assertThat(holidays).isNotEmpty();

        assertThat(holidays)
                .contains(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 5, 5));

        assertThat(holidays).allSatisfy(holiday -> {
            assertThat(holiday).isBetween(startDate, endDate);
        });
    }

    @Test
    void 祝日は重複せず昇順で取得できる() {

        LocalDate date = LocalDate.of(2026, 6, 15);

        List<LocalDate> holidays = holidayService.getHolidays(date);

        List<LocalDate> sortedHolidays = holidays.stream()
                .distinct()
                .sorted()
                .toList();

        assertThat(holidays).containsExactlyElementsOf(sortedHolidays);
    }
}
