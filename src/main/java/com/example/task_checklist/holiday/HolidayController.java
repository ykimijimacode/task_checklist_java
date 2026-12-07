package com.example.task_checklist.holiday;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/holidays")
public class HolidayController {

    private final HolidayService holidayService;
    private final Clock clock;

    public HolidayController(HolidayService holidayService, Clock clock) {
        this.holidayService = holidayService;
        this.clock = clock;
    }

    @GetMapping
    public HolidayResponse index() {

        LocalDate today = LocalDate.now(clock);
        YearMonth currentMonth = YearMonth.from(today);

        LocalDate startDate = currentMonth.minusYears(10).atDay(1);

        LocalDate endDate = currentMonth.plusYears(10).atEndOfMonth();

        return new HolidayResponse(startDate, endDate, holidayService.getHolidays(today));
    }
}