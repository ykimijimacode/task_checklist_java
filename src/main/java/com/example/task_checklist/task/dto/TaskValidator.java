package com.example.task_checklist.task.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TaskValidator implements ConstraintValidator<ValidTask, TaskForm> {

    @Override
    public boolean isValid(TaskForm task, ConstraintValidatorContext context) {

        if (task == null) {
            return true;
        }

        boolean valid = true;

        // 開始時間と終了時間の整合性
        if (task.getStartTime() != null
                && task.getDueTime() != null
                && task.getDueTime().isBefore(task.getStartTime())) {

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "は開始時間以降である必要があります")
                    .addPropertyNode("dueTime")
                    .addConstraintViolation();

            valid = false;
        }

        // リマインド設定の整合性
        if (Boolean.TRUE.equals(task.getRemindEnabled())
                && task.getRemindMinutesBefore() == null) {

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "を入力してください")
                    .addPropertyNode("remindMinutesBefore")
                    .addConstraintViolation();

            valid = false;
        }

        return valid;
    }
}