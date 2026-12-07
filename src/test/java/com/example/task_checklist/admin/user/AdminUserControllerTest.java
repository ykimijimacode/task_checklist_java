package com.example.task_checklist.admin.user;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;

import com.example.task_checklist.support.AbstractControllerIntegrationTest;

class AdminUserControllerTest extends AbstractControllerIntegrationTest {

    private static final String URL = "/admin/user/list";

    @Test
    void 未認証の場合_ログイン画面へリダイレクトする() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void 管理者権限の場合_一覧画面を表示できる() throws Exception {
        mockMvc.perform(get(URL).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user/list"));
    }

    @Test
    void 管理者権限の場合_一覧データをModelに設定する() throws Exception {
        mockMvc.perform(get(URL).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attributeExists("meta"));
    }

    @Test
    void 一般ユーザー権限の場合_403を返す() throws Exception {
        mockMvc.perform(get(URL).with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }
}