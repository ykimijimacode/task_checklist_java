
package com.example.task_checklist.support;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.auth.CustomUserDetailsService;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@Component
public class ControllerTestDataHelper {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public ControllerTestDataHelper(
            UserRepository userRepository,
            TaskRepository taskRepository,
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            Clock clock) {

        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    /**
     * テストユーザーを作成する
     */
    public User createUser(String name) {

        String email = "test-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordDigest(passwordEncoder.encode("password"))
                .role("user")
                .remindEnabled(true)
                .bulkRemindEnabled(true)
                .bulkRemindTime(LocalTime.of(8, 30))
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email)
                .orElseThrow();
    }

    /**
     * ログインユーザー情報を取得する
     */
    public CustomUserDetails getLoginUser(String email) {

        return (CustomUserDetails) userDetailsService.loadUserByUsername(email);
    }

    /**
     * 指定ユーザーにテストタスクを作成する
     */
    public Long createTask(Long userId, String title) {

        Task task = Task.builder()
                .userId(userId)
                .title(title)
                .body("")
                .taskDate(LocalDate.now(clock))
                .completed(false)
                .remindEnabled(false)
                .build();

        return taskRepository.save(task);
    }
}
