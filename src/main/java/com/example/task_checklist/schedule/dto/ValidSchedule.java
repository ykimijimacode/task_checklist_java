package com.example.task_checklist.schedule.dto;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = ScheduleValidator.class)
@Target(TYPE)
@Retention(RUNTIME)
public @interface ValidSchedule {

    String message() default "スケジュールの入力内容が正しくありません";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}