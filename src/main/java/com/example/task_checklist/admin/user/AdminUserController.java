package com.example.task_checklist.admin.user;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.task_checklist.meta.Meta;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserService;
import com.example.task_checklist.user.dto.UserForm;
import com.example.task_checklist.user.dto.UserMapper;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/user")
public class AdminUserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public AdminUserController(
            UserService userService,
            UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "") String name, @RequestParam(defaultValue = "1") int page,
            Model model) {

        int perPage = 10;
        // 検索条件に一致する全ユーザー数
        int totalCount = userService.countForList(name);

        Meta.Builder builder = Meta.builder(page, totalCount, perPage);

        // ユーザー一覧を取得
        List<User> users = userService.findForList(name, perPage, builder.offset());

        Meta meta = builder.build("/admin/user/list");

        model.addAttribute("users", userMapper.toListItems(users));
        model.addAttribute("name", name);
        model.addAttribute("meta", meta);

        Map<String, Object> paginationParams = new LinkedHashMap<>();
        paginationParams.put("name", name);
        model.addAttribute("paginationParams", paginationParams);

        return "admin/user/list";
    }

    @GetMapping("/new")
    public String newUserForm(Model model) {
        UserForm userForm = new UserForm();
        userForm.setRole("user");
        model.addAttribute("userForm", userForm);
        return "admin/user/new";
    }

    @GetMapping("/edit")
    public String edit(@RequestParam Long id, Model model) {
        User user = userService.findUserById(id);
        model.addAttribute("userForm", userMapper.toForm(user));
        return "admin/user/edit";
    }

    @PostMapping("/create")
    public String create(@Validated(UserForm.Create.class) @ModelAttribute("userForm") UserForm userForm,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "admin/user/new";
        }

        try {
            userService.create(userForm);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "duplicate", e.getMessage());
            return "admin/user/new";
        }

        return "redirect:/admin/user/list";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("userForm") UserForm userForm, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "admin/user/edit";
        }

        try {
            userService.updateForAdmin(userForm);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "duplicate", e.getMessage());
            return "admin/user/edit";
        }

        return "redirect:/admin/user/list";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id) {
        userService.deleteForAdmin(id);

        return "redirect:/admin/user/list";
    }
}