
package com.example.task_checklist.dev;

import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.stream.IntStream;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@Component
@Profile("dev")
public class DevelopmentDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DevelopmentDataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        String email = "admin@example.com";

        if (userRepository.findByEmail(email).isEmpty()) {

            try {
                User user = User.builder().name("テストユーザー").email(email)
                        .passwordDigest(passwordEncoder.encode("password")).role("admin").build();

                userRepository.save(user);

            } catch (Exception e) {
            }
        }
        IntStream.range(0, 10).forEach(i -> {

            String userEmail = "user" + i + "@example.com";
            try {
                if (userRepository.findByEmail(userEmail).isEmpty()) {

                    User user = User.builder().name("テストユーザー" + i).email(userEmail)
                            .passwordDigest(passwordEncoder.encode("password" + i)).role("user").build();

                    userRepository.save(user);

                }
            } catch (Exception e) {
            }

        });

        createE2eUser();

    }

    private void createE2eUser() {
        String email = "e2e-user@example.com";

        if (userRepository.findByEmail(email).isPresent()) {
            return;
        }

        User user = User.builder()
                .name("E2Eテストユーザー")
                .email(email)
                .passwordDigest(passwordEncoder.encode("e2e-password"))
                .role("user")
                .build();

        userRepository.save(user);
    }
}