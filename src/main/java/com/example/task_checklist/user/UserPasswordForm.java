package com.example.task_checklist.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserPasswordForm {

	@NotBlank(message = "現在のパスワードを入力してください")
	private String currentPassword;

	@NotBlank(message = "新しいパスワードを入力してください")
	@Size(min = 8, message = "パスワードは8文字以上で入力してください")
	private String newPassword;

	@NotBlank(message = "確認用パスワードを入力してください")
	private String newPasswordConfirm;
}