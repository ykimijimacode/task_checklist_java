package com.example.task_checklist.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.user.dto.UserEditForm;
import com.example.task_checklist.user.dto.UserForm;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserForm createUserForm() {
        UserForm form = new UserForm();
        form.setName("Test User");
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setRole("user");
        return form;
    }

    private UserEditForm createEditForm() {
        return UserEditForm.builder()
                .name("Updated User")
                .remindMinutesAgo(30)
                .remindEnabled(true)
                .bulkRemindTime(LocalTime.of(9, 0))
                .bulkRemindEnabled(false)
                .build();
    }

    @Test
    void ユーザー作成時にパスワードがハッシュ化される() {
        UserForm form = createUserForm();

        when(userRepository.findByEmail(form.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode(form.getPassword()))
                .thenReturn("encoded-password");

        userService.create(form);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertThat(savedUser.getName()).isEqualTo("Test User");
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
        assertThat(savedUser.getPasswordDigest()).isEqualTo("encoded-password");
        assertThat(savedUser.getRole()).isEqualTo("user");

        verify(passwordEncoder).encode("password123");
    }

    @Test
    void メールアドレスが重複している場合はユーザーを作成できない() {
        UserForm form = createUserForm();

        User existingUser = User.builder()
                .id(1L)
                .email(form.getEmail())
                .build();

        when(userRepository.findByEmail(form.getEmail()))
                .thenReturn(Optional.of(existingUser));

        assertThatThrownBy(() -> userService.create(form))
                .isInstanceOf(IllegalArgumentException.class);

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void 管理者更新でユーザー情報を更新できる() {
        UserForm form = createUserForm();
        form.setId(1L);

        User existingUser = User.builder()
                .id(1L)
                .email(form.getEmail())
                .build();

        when(userRepository.findByEmail(form.getEmail()))
                .thenReturn(Optional.of(existingUser));
        when(userRepository.updateForAdmin(any(User.class)))
                .thenReturn(1);

        userService.updateForAdmin(form);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).updateForAdmin(captor.capture());

        User updatedUser = captor.getValue();

        assertThat(updatedUser.getId()).isEqualTo(1L);
        assertThat(updatedUser.getName()).isEqualTo("Test User");
        assertThat(updatedUser.getEmail()).isEqualTo("test@example.com");
        assertThat(updatedUser.getRole()).isEqualTo("user");

        // 管理者更新ではパスワードを変更しない
        assertThat(updatedUser.getPasswordDigest()).isNull();
    }

    @Test
    void 管理者更新で存在しないユーザーを更新すると404エラーになる() {
        UserForm form = createUserForm();
        form.setId(999L);

        when(userRepository.findByEmail(form.getEmail()))
                .thenReturn(Optional.empty());
        when(userRepository.updateForAdmin(any(User.class)))
                .thenReturn(0);

        assertThatThrownBy(() -> userService.updateForAdmin(form))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> {
                    ResponseStatusException responseException =
                            (ResponseStatusException) exception;

                    assertThat(responseException.getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(responseException.getReason())
                            .isEqualTo("ユーザーが見つかりません");
                });

        verify(userRepository).findByEmail(form.getEmail());
        verify(userRepository).updateForAdmin(any(User.class));
    }

    @Test
    void 他のユーザーとメールアドレスが重複する場合は更新できない() {
        UserForm form = createUserForm();
        form.setId(1L);

        User existingUser = User.builder()
                .id(2L)
                .email(form.getEmail())
                .build();

        when(userRepository.findByEmail(form.getEmail()))
                .thenReturn(Optional.of(existingUser));

        assertThatThrownBy(() -> userService.updateForAdmin(form))
                .isInstanceOf(IllegalArgumentException.class);

        verify(userRepository, never()).updateForAdmin(any(User.class));
    }

    @Test
    void アカウント情報を更新できる() {
        User form = createEditForm().toUser();

        when(userRepository.updateForAccount(1L, form))
                .thenReturn(true);

        assertThatCode(() -> userService.updateAccount(1L, form))
                .doesNotThrowAnyException();

        verify(userRepository).updateForAccount(1L, form);
    }

    @Test
    void アカウント情報の更新に失敗した場合は例外が発生する() {
        User form = createEditForm().toUser();

        when(userRepository.updateForAccount(1L, form))
                .thenReturn(false);

        assertThatThrownBy(() -> userService.updateAccount(1L, form))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void パスワード変更時にハッシュ化して保存する() {
        when(passwordEncoder.encode("newPassword123"))
                .thenReturn("encoded-new-password");
        when(userRepository.updatePassword(1L, "encoded-new-password"))
                .thenReturn(true);

        assertThatCode(() -> userService.changePassword(1L, "newPassword123"))
                .doesNotThrowAnyException();

        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).updatePassword(1L, "encoded-new-password");
    }

    @Test
    void パスワード更新に失敗した場合は例外が発生する() {
        when(passwordEncoder.encode("newPassword123"))
                .thenReturn("encoded-new-password");
        when(userRepository.updatePassword(1L, "encoded-new-password"))
                .thenReturn(false);

        assertThatThrownBy(() -> userService.changePassword(1L, "newPassword123"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ユーザーが存在する場合は管理者による削除ができる() {
        Long id = 1L;

        when(userRepository.deleteById(id)).thenReturn(1);

        assertThatCode(() -> userService.deleteForAdmin(id))
                .doesNotThrowAnyException();

        verify(userRepository).deleteById(id);
    }

    @Test
    void 存在しないユーザーを管理者が削除すると404エラーになる() {
        Long id = 999L;

        when(userRepository.deleteById(id)).thenReturn(0);

        assertThatThrownBy(() -> userService.deleteForAdmin(id))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> {
                    ResponseStatusException responseException =
                            (ResponseStatusException) exception;

                    assertThat(responseException.getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(responseException.getReason())
                            .isEqualTo("ユーザーが見つかりません");
                });

        verify(userRepository).deleteById(id);
    }
}
