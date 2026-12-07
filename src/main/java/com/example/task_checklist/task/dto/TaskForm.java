package com.example.task_checklist.task.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@ValidTask
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskForm {

    private Long id;

    @NotBlank(message = "タイトルを入力してください")
    private String title;

    private String body;

    @NotNull(message = "日付を入力してください")
    private LocalDate taskDate;

    private LocalTime startTime;
    private LocalTime dueTime;

    @Min(value = 0, message = "リマインド時間は0以上で入力してください")
    private Integer remindMinutesBefore;

    private Boolean remindEnabled;

    private LocalDateTime remindAt;
    private Boolean completed;

    private Long scheduleId;
}