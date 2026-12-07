package com.example.task_checklist.schedule.dto;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ScheduleValidator
        implements ConstraintValidator<ValidSchedule, ScheduleForm> {

    private static final Set<String> VALID_CYCLE_TYPES = Set.of(
        "daily",
        "weekdays",
        "week_start",
        "week_end",
        "weekly",
        "monthly",
        "yearly"
    );

    @Override
    public boolean isValid(
            ScheduleForm form,
            ConstraintValidatorContext context) {

        if (form == null) {
            return true;
        }

        boolean valid = true;

        context.disableDefaultConstraintViolation();

        String cycleType = form.getCycleType();

        if (cycleType == null || !VALID_CYCLE_TYPES.contains(cycleType)) {
            addViolation(context, "cycleType", "周期の種類が正しくありません");
            valid = false;
        }

        if (form.getStartDate() == null) {
            addViolation(context, "startDate", "開始日は必須です");
            valid = false;
        }

        if (form.getEndDate() == null) {
            addViolation(context, "endDate", "終了日は必須です");
            valid = false;
        }

        if ("weekly".equals(cycleType)) {
            String[] cycleValue = form.getCycleValue();

            boolean hasValue = cycleValue != null
                && Arrays.stream(cycleValue)
                    .anyMatch(value -> value != null && !value.isBlank());

            if (!hasValue) {
                addViolation(context, "cycleValue", "週次の周期指定は必須です");
                valid = false;
            }
        }

        LocalDate startDate = form.getStartDate();
        LocalDate endDate = form.getEndDate();

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {
            addViolation(
                context,
                "endDate",
                "終了日は開始日以降である必要があります"
            );
            valid = false;
        }

        return valid;
    }

    private void addViolation(
            ConstraintValidatorContext context,
            String property,
            String message) {

        context.buildConstraintViolationWithTemplate(message)
            .addPropertyNode(property)
            .addConstraintViolation();
    }
}