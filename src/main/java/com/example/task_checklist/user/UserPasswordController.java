package com.example.task_checklist.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.task_checklist.auth.CustomUserDetails;

@Controller
@RequestMapping("/user/account/password")
public class UserPasswordController {

	private final UserService userService;
	private final PasswordEncoder passwordEncoder;

	public UserPasswordController(UserService userService, PasswordEncoder passwordEncoder) {
		this.userService = userService;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping
	public String show(Model model) {
		model.addAttribute("user", new UserPasswordForm());
		return "user/account/password";
	}

	@PostMapping
	public String update(@AuthenticationPrincipal CustomUserDetails userDetails, Authentication authentication,
			@ModelAttribute("user") UserPasswordForm form, BindingResult bindingResult, HttpServletRequest request,
			HttpServletResponse response, Model model) {

		// 現在のパスワード
		if (form.getCurrentPassword() == null || form.getCurrentPassword().isBlank()) {
			bindingResult.rejectValue("currentPassword", "NotBlank", "現在のパスワードを入力してください");
		} else if (!passwordEncoder.matches(form.getCurrentPassword(), userDetails.getPassword())) {
			bindingResult.rejectValue("currentPassword", "Invalid", "現在のパスワードが正しくありません");
		}

		// 新しいパスワード
		if (form.getNewPassword() == null || form.getNewPassword().isBlank()) {
			bindingResult.rejectValue("newPassword", "NotBlank", "新しいパスワードを入力してください");
		} else if (form.getNewPassword().length() < 8) {
			bindingResult.rejectValue("newPassword", "Size", "新しいパスワードは8文字以上で入力してください");
		}

		// 確認用パスワード
		if (form.getNewPasswordConfirm() == null || form.getNewPasswordConfirm().isBlank()) {
			bindingResult.rejectValue("newPasswordConfirm", "NotBlank", "新しいパスワード（確認）を入力してください");
		} else if (form.getNewPasswordConfirm().length() < 8) {
			bindingResult.rejectValue("newPasswordConfirm", "Size", "新しいパスワード（確認）は8文字以上で入力してください");
		}

		// パスワードの一致
		if (form.getNewPassword() != null && form.getNewPasswordConfirm() != null
				&& !form.getNewPassword().equals(form.getNewPasswordConfirm())) {
			bindingResult.rejectValue("newPasswordConfirm", "Mismatch", "パスワードが一致しません");
		}

		if (bindingResult.hasErrors()) {
			return "user/account/password";
		}

		// パスワード更新
		userService.changePassword(userDetails.getId(), form.getNewPassword());

		// Spring Securityのログアウト処理
		new SecurityContextLogoutHandler().logout(request, response, authentication);

		return "redirect:/login?passwordChanged";
	}
}