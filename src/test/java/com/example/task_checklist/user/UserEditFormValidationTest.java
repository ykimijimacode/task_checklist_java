package com.example.task_checklist.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.example.task_checklist.user.dto.UserEditForm;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class UserEditFormValidationTest {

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

    private UserEditForm validForm() {
        return UserEditForm.builder()
                .name("Test User")
                .remindMinutesAgo(30)
                .remindEnabled(true)
                .bulkRemindEnabled(false)
                .bulkRemindTime(LocalTime.of(9, 0))
                .build();
    }

    @Test
    void 名前が空の場合は無効である() {
        UserEditForm form = validForm();
        form.setName("");

        assertInvalidField(form, "name");
    }

    @Test
    void リマインド時間が未設定の場合は無効である() {
        UserEditForm form = validForm();
        form.setRemindMinutesAgo(null);

        assertInvalidField(form, "remindMinutesAgo");
    }

    @Test
    void リマインド時間が0未満の場合は無効である() {
        UserEditForm form = validForm();
        form.setRemindMinutesAgo(-1);

        assertInvalidField(form, "remindMinutesAgo");
    }

    @Test
    void リマインド時間が300を超える場合は無効である() {
        UserEditForm form = validForm();
        form.setRemindMinutesAgo(301);

        assertInvalidField(form, "remindMinutesAgo");
    }

    @Test
    void リマインド時間が0の場合は有効である() {
        UserEditForm form = validForm();
        form.setRemindMinutesAgo(0);

        assertValid(form);
    }

    @Test
    void リマインド時間が300の場合は有効である() {
        UserEditForm form = validForm();
        form.setRemindMinutesAgo(300);

        assertValid(form);
    }

    @Test
    void リマインド設定が未設定の場合は無効である() {
        UserEditForm form = validForm();
        form.setRemindEnabled(null);

        assertInvalidField(form, "remindEnabled");
    }

    @Test
    void 一括リマインド設定が未設定の場合は無効である() {
        UserEditForm form = validForm();
        form.setBulkRemindEnabled(null);

        assertInvalidField(form, "bulkRemindEnabled");
    }

    @Test
    void 一括リマインド時刻が未設定でも有効である() {
        UserEditForm form = validForm();
        form.setBulkRemindTime(null);

        assertValid(form);
    }

    private void assertInvalidField(UserEditForm form, String field) {
        Set<ConstraintViolation<UserEditForm>> violations =
                validator.validate(form);

        assertThat(violations)
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals(field));
    }

    private void assertValid(UserEditForm form) {
        Set<ConstraintViolation<UserEditForm>> violations =
                validator.validate(form);

        assertThat(violations).isEmpty();
    }
}
