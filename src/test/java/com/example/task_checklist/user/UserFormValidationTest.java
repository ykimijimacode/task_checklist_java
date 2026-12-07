package com.example.task_checklist.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.example.task_checklist.user.dto.UserForm;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class UserFormValidationTest {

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

    private UserForm validForm() {
        UserForm form = new UserForm();
        form.setName("Test User");
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setRole("user");
        return form;
    }

    @Test
    void 名前が空の場合は無効である() {
        UserForm form = validForm();
        form.setName(null);

        Set<ConstraintViolation<UserForm>> violations =
                validator.validate(form, UserForm.Create.class);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("name"));
    }

    @Test
    void メールアドレスが空の場合は無効である() {
        UserForm form = validForm();
        form.setEmail("");

        Set<ConstraintViolation<UserForm>> violations =
                validator.validate(form, UserForm.Create.class);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("email"));
    }

    @Test
    void メールアドレスの形式が不正な場合は無効である() {
        UserForm form = validForm();
        form.setEmail("invalid-email");

        Set<ConstraintViolation<UserForm>> violations =
                validator.validate(form, UserForm.Create.class);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("email"));
    }

    @Test
    void パスワードが8文字未満の場合は無効である() {
        UserForm form = validForm();
        form.setPassword("1234567");

        Set<ConstraintViolation<UserForm>> violations =
                validator.validate(form, UserForm.Create.class);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("password"));
    }

    @Test
    void パスワードが8文字以上の場合は有効である() {
        UserForm form = validForm();

        Set<ConstraintViolation<UserForm>> violations =
                validator.validate(form, UserForm.Create.class);

        assertThat(violations).isEmpty();
    }

    @Test
    void ロールが不正な場合は無効である() {
        UserForm form = validForm();
        form.setRole("invalid");

        Set<ConstraintViolation<UserForm>> violations =
                validator.validate(form, UserForm.Create.class);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("role"));
    }

    @Test
    void 更新時はパスワード未入力でも有効である() {
        UserForm form = validForm();
        form.setPassword(null);

        Set<ConstraintViolation<UserForm>> violations =
                validator.validate(form);

        assertThat(violations).isEmpty();
    }
}
