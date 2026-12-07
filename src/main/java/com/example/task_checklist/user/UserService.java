package com.example.task_checklist.user;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.user.dto.UserForm;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    }

    public int countForList(String name) {
        return userRepository.countForList(name);
    }

    public List<User> findForList(String name, int limit, int offset) {
        return userRepository.findForList(name, limit, offset);
    }

    public void create(UserForm userForm) {

        // メールアドレスの重複チェック
        if (userRepository.findByEmail(userForm.getEmail()).isPresent()) {
            throw new IllegalArgumentException("このメールアドレスは既に登録されています");
        }

        User user = User.builder().name(userForm.getName()).email(userForm.getEmail())
                .passwordDigest(passwordEncoder.encode(userForm.getPassword())).role(userForm.getRole()).build();

        userRepository.save(user);
    }

    public void updateForAdmin(UserForm userForm) {

        // メールアドレスの重複チェック
        Optional<User> existingUser = userRepository.findByEmail(userForm.getEmail());
        if (existingUser.isPresent() && !existingUser.get().getId().equals(userForm.getId())) {
            throw new IllegalArgumentException("このメールアドレスは既に登録されています");
        }

        User user = User.builder().id(userForm.getId()).name(userForm.getName()).email(userForm.getEmail())
                .role(userForm.getRole()).build();

        int updatedCount = userRepository.updateForAdmin(user);

        if (updatedCount == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "ユーザーが見つかりません"
            );
        }
    }

    @Transactional
    public void updateAccount(Long userId, User form) {

        boolean updated = userRepository.updateForAccount(userId, form);

        if (!updated) {
            throw new IllegalArgumentException("アカウント情報を更新できませんでした。");
        }
    }

    @Transactional
    public void changePassword(Long userId, String newPassword) {

        String encodedPassword = passwordEncoder.encode(newPassword);

        boolean updated = userRepository.updatePassword(userId, encodedPassword);

        if (!updated) {
            throw new IllegalArgumentException("パスワードを更新できませんでした。");
        }
    }

    public void deleteForAdmin(Long id) {
        int deletedCount = userRepository.deleteById(id);

        if (deletedCount == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "ユーザーが見つかりません"
            );
        }
    }
}