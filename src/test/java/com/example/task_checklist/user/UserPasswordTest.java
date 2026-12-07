package com.example.task_checklist.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.example.task_checklist.auth.CustomUserDetailsService;

@SpringBootTest
@Transactional
class UserPasswordTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private static final String URL = "/user/account/password";

    private String email;
    private Long userId;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity())
                .build();

        email = "test-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name("テストユーザー")
                .email(email)
                .passwordDigest(passwordEncoder.encode("old_password"))
                .role("user")
                .remindMinutesAgo(5)
                .remindEnabled(true)
                .bulkRemindEnabled(false)
                .build();

        userRepository.save(user);

        userId = userRepository.findByEmail(email).orElseThrow().getId();
    }

    private UserDetails loginUser() {
        return customUserDetailsService.loadUserByUsername(email);
    }

    @Test
    void 未ログインの場合はログイン画面へリダイレクトする() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void パスワード変更画面を表示する() throws Exception {
        mockMvc.perform(get(URL).with(user(loginUser())))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/password"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void 現在のパスワードが間違っている場合は更新されない() throws Exception {
        mockMvc.perform(post(URL)
                .with(user(loginUser()))
                .with(csrf())
                .param("currentPassword", "wrong_password")
                .param("newPassword", "new_password")
                .param("newPasswordConfirm", "new_password"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/password"))
                .andExpect(model().attributeHasFieldErrors("user", "currentPassword"));

        User updatedUser = userRepository.findById(userId).orElseThrow();

        assertThat(passwordEncoder.matches("old_password", updatedUser.getPasswordDigest()))
                .isTrue();
        assertThat(passwordEncoder.matches("new_password", updatedUser.getPasswordDigest()))
                .isFalse();
    }

    @Test
    void 新しいパスワードが8文字未満の場合は更新されない() throws Exception {
        mockMvc.perform(post(URL)
                .with(user(loginUser()))
                .with(csrf())
                .param("currentPassword", "old_password")
                .param("newPassword", "short")
                .param("newPasswordConfirm", "short"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/password"))
                .andExpect(model().attributeHasFieldErrors("user", "newPassword"))
                .andExpect(model().attributeHasFieldErrors("user", "newPasswordConfirm"));

        User updatedUser = userRepository.findById(userId).orElseThrow();

        assertThat(passwordEncoder.matches("old_password", updatedUser.getPasswordDigest()))
                .isTrue();
    }

    @Test
    void 新しいパスワードと確認用パスワードが一致しない場合は更新されない() throws Exception {
        mockMvc.perform(post(URL)
                .with(user(loginUser()))
                .with(csrf())
                .param("currentPassword", "old_password")
                .param("newPassword", "new_password")
                .param("newPasswordConfirm", "different_password"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/password"))
                .andExpect(model().attributeHasFieldErrors("user", "newPasswordConfirm"));

        User updatedUser = userRepository.findById(userId).orElseThrow();

        assertThat(passwordEncoder.matches("old_password", updatedUser.getPasswordDigest()))
                .isTrue();
    }

    @Test
    void パスワード変更に成功した場合はログアウトする() throws Exception {
        mockMvc.perform(post(URL)
                .with(user(loginUser()))
                .with(csrf())
                .param("currentPassword", "old_password")
                .param("newPassword", "new_password")
                .param("newPasswordConfirm", "new_password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?passwordChanged"));

        User updatedUser = userRepository.findById(userId).orElseThrow();

        assertThat(passwordEncoder.matches("new_password", updatedUser.getPasswordDigest()))
                .isTrue();
        assertThat(passwordEncoder.matches("old_password", updatedUser.getPasswordDigest()))
                .isFalse();
    }
}
