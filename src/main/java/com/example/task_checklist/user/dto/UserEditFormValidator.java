package com.example.task_checklist.user.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UserEditFormValidator
        implements ConstraintValidator<ValidUserEditForm, UserEditForm> {

    @Override
    public boolean isValid(
            UserEditForm form,
            ConstraintValidatorContext context) {

        if (form == null) {
            return true;
        }

        // 一括リマインドが無効なら時刻は不要
        if (!Boolean.TRUE.equals(form.getBulkRemindEnabled())) {
            return true;
        }

        // 一括リマインドが有効なら時刻が必須
        if (form.getBulkRemindTime() == null) {
            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                    "一括リマインド時刻を入力してください。")
                    .addPropertyNode("bulkRemindTime")
                    .addConstraintViolation();

            return false;
        }

        return true;
    }
}