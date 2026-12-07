package com.example.task_checklist.task;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.example.task_checklist.task.dto.TaskForm;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class TaskValidatorTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-11-01T00:00:00+09:00"),
            ZoneId.of("Asia/Tokyo")
    );

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private TaskForm validForm() {
        return TaskForm.builder()
                .title("テストタスク")
                .taskDate(LocalDate.now(clock))
                .startTime(LocalTime.of(10, 0))
                .dueTime(LocalTime.of(11, 0))
                .remindEnabled(true)
                .remindMinutesBefore(30)
                .build();
    }

    private Set<ConstraintViolation<TaskForm>> validate(TaskForm form) {
        return validator.validate(form);
    }

    private boolean hasViolation(
            Set<ConstraintViolation<TaskForm>> violations,
            String property) {
        return violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }

    @Test
    void 正常な入力の場合は有効である() {
        TaskForm form = validForm();

        assertThat(validate(form)).isEmpty();
    }

    @Test
    void タイトルが空の場合は無効である() {
        TaskForm form = validForm();
        form.setTitle("");

        Set<ConstraintViolation<TaskForm>> violations = validate(form);

        assertThat(hasViolation(violations, "title")).isTrue();
    }

    @Test
    void タスク日付がnullの場合は無効である() {
        TaskForm form = validForm();
        form.setTaskDate(null);

        Set<ConstraintViolation<TaskForm>> violations = validate(form);

        assertThat(hasViolation(violations, "taskDate")).isTrue();
    }

    @Test
    void リマインドが有効で通知までの時間がnullの場合は無効である() {
        TaskForm form = validForm();
        form.setRemindMinutesBefore(null);

        Set<ConstraintViolation<TaskForm>> violations = validate(form);

        assertThat(hasViolation(violations, "remindMinutesBefore")).isTrue();
    }

    @Test
    void 通知までの時間が負の値の場合は無効である() {
        TaskForm form = validForm();
        form.setRemindMinutesBefore(-1);

        Set<ConstraintViolation<TaskForm>> violations = validate(form);

        assertThat(hasViolation(violations, "remindMinutesBefore")).isTrue();
    }

    @Test
    void 開始時刻より期限時刻が前の場合は無効である() {
        TaskForm form = validForm();
        form.setStartTime(LocalTime.of(10, 0));
        form.setDueTime(LocalTime.of(9, 0));

        Set<ConstraintViolation<TaskForm>> violations = validate(form);

        assertThat(hasViolation(violations, "dueTime")).isTrue();
    }

    @Test
    void リマインドが無効で通知までの時間がnullの場合は有効である() {
        TaskForm form = validForm();
        form.setRemindEnabled(false);
        form.setRemindMinutesBefore(null);

        assertThat(validate(form)).isEmpty();
    }
}
