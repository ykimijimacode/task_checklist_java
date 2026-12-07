package com.example.task_checklist.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class UserPasswordFormValidationTest {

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

    private UserPasswordForm validForm() {
        UserPasswordForm form = new UserPasswordForm();
        form.setCurrentPassword("oldPassword123");
        form.setNewPassword("newPassword123");
        form.setNewPasswordConfirm("newPassword123");
        return form;
    }

    @Test
    void 現在のパスワードが空の場合は無効である() {
        UserPasswordForm form = validForm();
        form.setCurrentPassword("");

        assertInvalidField(form, "currentPassword");
    }

    @Test
    void 新しいパスワードが空の場合は無効である() {
        UserPasswordForm form = validForm();
        form.setNewPassword("");

        assertInvalidField(form, "newPassword");
    }

    @Test
    void 新しいパスワードが8文字未満の場合は無効である() {
        UserPasswordForm form = validForm();
        form.setNewPassword("1234567");

        assertInvalidField(form, "newPassword");
    }

    @Test
    void 新しいパスワードが8文字の場合は有効である() {
        UserPasswordForm form = validForm();
        form.setNewPassword("12345678");

        assertValid(form);
    }

    @Test
    void 確認用パスワードが空の場合は無効である() {
        UserPasswordForm form = validForm();
        form.setNewPasswordConfirm("");

        assertInvalidField(form, "newPasswordConfirm");
    }

    @Test
    void 全項目が正しい場合は有効である() {
        assertValid(validForm());
    }

    private void assertInvalidField(UserPasswordForm form, String field) {
        Set<ConstraintViolation<UserPasswordForm>> violations =
                validator.validate(form);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals(field));
    }

    private void assertValid(UserPasswordForm form) {
        Set<ConstraintViolation<UserPasswordForm>> violations =
                validator.validate(form);

        assertThat(violations).isEmpty();
    }
}
