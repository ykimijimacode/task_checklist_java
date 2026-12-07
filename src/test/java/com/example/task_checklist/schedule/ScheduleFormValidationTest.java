
package com.example.task_checklist.schedule;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.example.task_checklist.schedule.dto.ScheduleForm;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class ScheduleFormValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private ScheduleForm createForm(
            String cycleType,
            String[] cycleValue,
            LocalDate startDate,
            LocalDate endDate) {

        return ScheduleForm.builder()
            .cycleType(cycleType)
            .cycleValue(cycleValue)
            .startDate(startDate)
            .endDate(endDate)
            .holidayCancel(false)
            .build();
    }

    private Set<String> getInvalidProperties(ScheduleForm form) {
        return validator.validate(form).stream()
            .map(violation -> violation.getPropertyPath().toString())
            .collect(Collectors.toSet());
    }

    @Test
    void 正常なdailyスケジュールは有効() {
        ScheduleForm form = createForm(
            "daily",
            null,
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        );

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void 正常なweeklyスケジュールは有効() {
        ScheduleForm form = createForm(
            "weekly",
            new String[] {"1", "3", "5"},
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        );

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void cycleTypeが不正なら無効() {
        ScheduleForm form = createForm(
            "invalid",
            null,
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        );

        assertTrue(getInvalidProperties(form).contains("cycleType"));
    }

    @Test
    void startDateが未入力なら無効() {
        ScheduleForm form = createForm(
            "daily",
            null,
            null,
            LocalDate.of(2026, 11, 30)
        );

        assertTrue(getInvalidProperties(form).contains("startDate"));
    }

    @Test
    void endDateが未入力なら無効() {
        ScheduleForm form = createForm(
            "daily",
            null,
            LocalDate.of(2026, 11, 1),
            null
        );

        assertTrue(getInvalidProperties(form).contains("endDate"));
    }

    @Test
    void weeklyでcycleValueが未入力なら無効() {
        ScheduleForm form = createForm(
            "weekly",
            null,
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        );

        assertTrue(getInvalidProperties(form).contains("cycleValue"));
    }

    @Test
    void weeklyでcycleValueが空文字だけなら無効() {
        ScheduleForm form = createForm(
            "weekly",
            new String[] {"", "  ", null},
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        );

        assertTrue(getInvalidProperties(form).contains("cycleValue"));
    }

    @Test
    void weekly以外ならcycleValueが未入力でも有効() {
        ScheduleForm form = createForm(
            "monthly",
            null,
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 30)
        );

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void endDateがstartDateより前なら無効() {
        ScheduleForm form = createForm(
            "daily",
            null,
            LocalDate.of(2026, 11, 20),
            LocalDate.of(2026, 11, 10)
        );

        assertTrue(getInvalidProperties(form).contains("endDate"));
    }

    @Test
    void endDateとstartDateが同じなら有効() {
        LocalDate date = LocalDate.of(2026, 11, 20);

        ScheduleForm form = createForm(
            "daily",
            null,
            date,
            date
        );

        assertTrue(validator.validate(form).isEmpty());
    }
}
