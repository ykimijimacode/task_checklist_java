package com.example.task_checklist.user.dto;

import java.time.LocalTime;

import com.example.task_checklist.user.User;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@ValidUserEditForm
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEditForm {

    @NotBlank(message = "名前を入力してください")
    private String name;

    @NotNull(message = "リマインド時間を指定してください")
    @Min(value = 0, message = "リマインド時間は0以上で入力してください")
    @Max(value = 300, message = "リマインド時間は300以下で入力してください")
    private Integer remindMinutesAgo;

    @NotNull(message = "リマインド設定を指定してください")
    private Boolean remindEnabled;

    @NotNull(message = "一括リマインド設定を指定してください")
    private Boolean bulkRemindEnabled;

    private LocalTime bulkRemindTime;

    public User toUser() {
        return User.builder().name(name).remindMinutesAgo(remindMinutesAgo).remindEnabled(remindEnabled)
                .bulkRemindTime(bulkRemindTime).bulkRemindEnabled(bulkRemindEnabled).build();
    }
}