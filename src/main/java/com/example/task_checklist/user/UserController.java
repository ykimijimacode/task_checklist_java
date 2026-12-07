package com.example.task_checklist.user;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.user.dto.UserEditForm;
import com.example.task_checklist.user.dto.UserInfoItem;
import com.example.task_checklist.user.dto.UserMapper;

import jakarta.validation.Valid;

@Controller
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping("/user/account")
    public String show(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        User user = userService.findUserById(userDetails.getId());

        UserInfoItem userInfo = userMapper.toInfoItem(user);

        model.addAttribute("user", userInfo);

        return "user/account/detail";
    }

    @GetMapping("/user/account/edit")
    public String edit(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        User user = userService.findUserById(userDetails.getId());

        UserEditForm form = userMapper.toEditForm(user);

        model.addAttribute("user", form);

        return "user/account/edit";
    }

    @PostMapping("/user/account/update")
    public String update(@AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("user") UserEditForm form, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        // バリデーションエラーがあれば編集画面に戻る
        if (bindingResult.hasErrors()) {
            return "user/account/edit";
        }

        // 一括リマインドが無効なら時刻をクリア
        if (!Boolean.TRUE.equals(form.getBulkRemindEnabled())) {
            form.setBulkRemindTime(null);
        }

        userService.updateAccount(userDetails.getId(), form.toUser());

        redirectAttributes.addFlashAttribute("successMessage", "アカウント情報を更新しました。");

        return "redirect:/user/account";
    }

}