
package com.example.task_checklist.holiday;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HolidayController.class)
class HolidayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Clock clock;

    @TestConfiguration
    static class TestConfig {

        @Bean
        Clock clock() {
            return Clock.fixed(
                    Instant.parse("2026-11-01T00:00:00+09:00"),
                    ZoneId.of("Asia/Tokyo"));
        }
    }

    @MockitoBean
    private HolidayService holidayService;

    private LocalDate today;
    private LocalDate startDate;
    private LocalDate endDate;

    @BeforeEach
    void setUp() {

        today = LocalDate.now(clock);

        YearMonth currentMonth = YearMonth.from(today);

        startDate = currentMonth.minusYears(10).atDay(1);
        endDate = currentMonth.plusYears(10).atEndOfMonth();
    }

    @Test
    void 祝日情報を取得した場合_期間と祝日一覧を返す() throws Exception {

        List<LocalDate> holidays = List.of(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 12));

        when(holidayService.getHolidays(today)).thenReturn(holidays);

        mockMvc.perform(get("/api/v1/holidays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.validFrom").value(startDate.toString()))
                .andExpect(jsonPath("$.validTo").value(endDate.toString()))
                .andExpect(jsonPath("$.holidays.length()").value(2))
                .andExpect(jsonPath("$.holidays[0]").value("2026-01-01"))
                .andExpect(jsonPath("$.holidays[1]").value("2026-01-12"));

        verify(holidayService).getHolidays(today);
    }
}
