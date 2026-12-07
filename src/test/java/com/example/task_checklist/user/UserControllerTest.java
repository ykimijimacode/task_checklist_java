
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

import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.user.dto.UserInfoItem;

class UserControllerTest extends AbstractControllerIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    private static final String DETAIL_URL = "/user/account";
    private static final String EDIT_URL = "/user/account/edit";
    private static final String UPDATE_URL = "/user/account/update";

    private Long userId;
    private CustomUserDetails loginUser;

    @BeforeEach
    void setup() {
        User user = testDataHelper.createUser("User Test");
        userId = user.getId();
        loginUser = testDataHelper.getLoginUser(user.getEmail());
    }

    @Test
    void 認証されていない場合はログイン画面へリダイレクトする() throws Exception {
        mockMvc.perform(get(DETAIL_URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void ログインユーザーのアカウント情報を表示する() throws Exception {
        MvcResult result = mockMvc.perform(get(DETAIL_URL).with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/detail"))
                .andExpect(model().attributeExists("user"))
                .andReturn();

        UserInfoItem userInfo = (UserInfoItem) result.getModelAndView()
                .getModel().get("user");

        assertThat(userInfo.role()).isEqualTo("ユーザー");
        assertThat(userInfo.bulkRemindTime()).isEqualTo("08:30");
    }

    @Test
    void アカウント編集画面を表示する() throws Exception {
        mockMvc.perform(get(EDIT_URL).with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/edit"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void 正常な入力の場合はアカウント情報を更新できる() throws Exception {
        mockMvc.perform(post(UPDATE_URL)
                .with(user(loginUser))
                .with(csrf())
                .param("name", "updated name")
                .param("remindEnabled", "true")
                .param("remindMinutesAgo", "10")
                .param("bulkRemindEnabled", "false")
                .param("bulkRemindTime", "09:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(DETAIL_URL));

        // DBの更新結果を確認
        User updatedUser = userRepository.findById(userId).orElseThrow();

        assertThat(updatedUser.getName()).isEqualTo("updated name");
        assertThat(updatedUser.getRemindEnabled()).isTrue();
        assertThat(updatedUser.getRemindMinutesAgo()).isEqualTo(10);
        assertThat(updatedUser.getBulkRemindEnabled()).isFalse();

        // 一括リマインドが無効なので時刻もクリアされる
        assertThat(updatedUser.getBulkRemindTime()).isNull();
    }

    @Test
    void 名前が空欄の場合は更新されない() throws Exception {
        mockMvc.perform(post(UPDATE_URL)
                .with(user(loginUser))
                .with(csrf())
                .param("name", "")
                .param("remindEnabled", "true")
                .param("remindMinutesAgo", "10")
                .param("bulkRemindEnabled", "false"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/edit"))
                .andExpect(model().attributeHasFieldErrors("user", "name"));

        User unchangedUser = userRepository.findById(userId).orElseThrow();

        assertThat(unchangedUser.getName()).isEqualTo("User Test");
    }

    @Test
    void 一括リマインドが有効で時刻が未入力の場合は更新されない() throws Exception {
        mockMvc.perform(post(UPDATE_URL)
                .with(user(loginUser))
                .with(csrf())
                .param("name", "updated name")
                .param("remindEnabled", "true")
                .param("remindMinutesAgo", "10")
                .param("bulkRemindEnabled", "true")
                .param("bulkRemindTime", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("user/account/edit"))
                .andExpect(model().attributeHasFieldErrors("user", "bulkRemindTime"));

        User unchangedUser = userRepository.findById(userId).orElseThrow();

        assertThat(unchangedUser.getName()).isEqualTo("User Test");
        assertThat(unchangedUser.getBulkRemindTime()).isEqualTo(LocalTime.of(8, 30));
    }
}
