package com.example.task_checklist.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * テスト用ユーザーを作成する
     */
    private User createUser(String name) {
        String email = "repository-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordDigest("test-password")
                .role("user")
                .remindMinutesAgo(10)
                .remindEnabled(true)
                .bulkRemindEnabled(false)
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email).orElseThrow();
    }

    @Test
    void IDでユーザーを取得できる() {
        User savedUser = createUser("Repository Test");

        Optional<User> result = userRepository.findById(savedUser.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(savedUser.getId());
        assertThat(result.get().getName()).isEqualTo("Repository Test");
        assertThat(result.get().getEmail()).isEqualTo(savedUser.getEmail());
        assertThat(result.get().getPasswordDigest()).isEqualTo("test-password");
        assertThat(result.get().getRole()).isEqualTo("user");
    }

    @Test
    void メールアドレスでユーザーを取得できる() {
        User savedUser = createUser("Email Test");

        Optional<User> result =
                userRepository.findByEmail(savedUser.getEmail());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(savedUser.getId());
        assertThat(result.get().getName()).isEqualTo("Email Test");
    }

    @Test
    void 名前検索とページングと降順ソートができる() {
        User user1 = createUser("Repository User A");
        User user2 = createUser("Repository User B");
        User user3 = createUser("Repository User C");
        createUser("Other User");

        List<User> firstPage =
                userRepository.findForList("Repository User", 2, 0);

        List<User> secondPage =
                userRepository.findForList("Repository User", 2, 2);

        assertThat(userRepository.countForList("Repository User")).isEqualTo(3);

        assertThat(firstPage).hasSize(2);
        assertThat(secondPage).hasSize(1);

        // Rails版の一覧表示と同じくID降順
        assertThat(firstPage.get(0).getId()).isEqualTo(user3.getId());
        assertThat(firstPage.get(1).getId()).isEqualTo(user2.getId());
        assertThat(secondPage.get(0).getId()).isEqualTo(user1.getId());
    }

    @Test
    void 検索条件が空の場合は全ユーザーを取得できる() {
        User user1 = createUser("First User");
        User user2 = createUser("Second User");

        List<User> result =
                userRepository.findForList(null, 100, 0);

        assertThat(result)
                .anyMatch(user -> user.getId().equals(user1.getId()));
        assertThat(result)
                .anyMatch(user -> user.getId().equals(user2.getId()));
    }

    @Test
    void アカウント情報を更新できる() {
        User savedUser = createUser("Before Update");

        User updateUser = User.builder()
                .name("After Update")
                .email(savedUser.getEmail())
                .remindMinutesAgo(30)
                .remindEnabled(false)
                .bulkRemindTime(LocalTime.of(9, 30))
                .bulkRemindEnabled(true)
                .build();

        boolean result = userRepository.updateForAccount(
                savedUser.getId(),
                updateUser
        );

        assertThat(result).isTrue();

        User updatedUser =
                userRepository.findById(savedUser.getId()).orElseThrow();

        assertThat(updatedUser.getName()).isEqualTo("After Update");
        assertThat(updatedUser.getRemindMinutesAgo()).isEqualTo(30);
        assertThat(updatedUser.getRemindEnabled()).isFalse();
        assertThat(updatedUser.getBulkRemindTime()).isEqualTo(LocalTime.of(9, 30));
        assertThat(updatedUser.getBulkRemindEnabled()).isTrue();
    }

    @Test
    void パスワードを更新できる() {
        User savedUser = createUser("Password Test");

        boolean result = userRepository.updatePassword(
                savedUser.getId(),
                "new-encoded-password"
        );

        assertThat(result).isTrue();

        User updatedUser =
                userRepository.findById(savedUser.getId()).orElseThrow();

        assertThat(updatedUser.getPasswordDigest()).isEqualTo("new-encoded-password");
    }

    @Test
    void 論理削除されたユーザーは検索結果から除外される() {
        User savedUser = createUser("Delete Test");

        userRepository.deleteById(savedUser.getId());

        assertThat(userRepository.findById(savedUser.getId())).isEmpty();
        assertThat(userRepository.findByEmail(savedUser.getEmail())).isEmpty();

        // 物理削除ではなく discarded_at が設定されていることも確認
        Object discardedAt = jdbcTemplate.queryForObject(
                "SELECT discarded_at FROM users WHERE id = ?",
                Object.class,
                savedUser.getId()
        );

        assertThat(discardedAt).isNotNull();
    }

    @Test
    void 指定時刻の前後30秒以内で一括リマインド対象を取得できる() {
        LocalTime targetTime = LocalTime.of(10, 0);
        LocalDateTime todayStart = LocalDateTime.of(2026, 11, 23, 0, 0);

        User targetUser = createBulkRemindUser(
                "Target User",
                targetTime,
                true,
                null
        );

        createBulkRemindUser(
                "Disabled User",
                targetTime,
                false,
                null
        );

        createBulkRemindUser(
                "Outside Time User",
                targetTime.plusMinutes(1),
                true,
                null
        );

        createBulkRemindUser(
                "Already Reminded User",
                targetTime,
                true,
                todayStart.plusHours(1)
        );

        createBulkRemindUser(
                "Yesterday Reminded User",
                targetTime,
                true,
                todayStart.minusSeconds(1)
        );

        List<User> result = userRepository.findBulkRemindTargets(
                targetTime.minusSeconds(30),
                targetTime.plusSeconds(30),
                todayStart
        );

        assertThat(result).hasSize(2);
        assertThat(result)
                .anyMatch(user -> user.getId().equals(targetUser.getId()));
        assertThat(result)
                .anyMatch(user -> user.getName().equals("Yesterday Reminded User"));
    }

    @Test
    void 日付をまたぐ時刻範囲でも一括リマインド対象を取得できる() {
        LocalDateTime todayStart = LocalDateTime.of(2026, 11, 23, 0, 0);

        User earlyUser = createBulkRemindUser(
                "Early User",
                LocalTime.of(0, 0, 15),
                true,
                null
        );

        User lateUser = createBulkRemindUser(
                "Late User",
                LocalTime.of(23, 59, 45),
                true,
                null
        );

        createBulkRemindUser(
                "Middle User",
                LocalTime.of(12, 0),
                true,
                null
        );

        List<User> result = userRepository.findBulkRemindTargets(
                LocalTime.of(23, 59, 30),
                LocalTime.of(0, 0, 30),
                todayStart
        );

        assertThat(result).hasSize(2);
        assertThat(result)
                .anyMatch(user -> user.getId().equals(earlyUser.getId()));
        assertThat(result)
                .anyMatch(user -> user.getId().equals(lateUser.getId()));
    }

    private User createBulkRemindUser(
            String name,
            LocalTime bulkRemindTime,
            boolean enabled,
            LocalDateTime lastRemindedAt
    ) {
        String email = "bulk-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordDigest("test-password")
                .role("user")
                .remindEnabled(true)
                .bulkRemindTime(bulkRemindTime)
                .bulkRemindEnabled(enabled)
                .build();

        userRepository.save(user);

        User savedUser = userRepository.findByEmail(email).orElseThrow();

        if (lastRemindedAt != null) {
            jdbcTemplate.update(
                    "UPDATE users SET last_reminded_at = ? WHERE id = ?",
                    lastRemindedAt,
                    savedUser.getId()
            );
        }

        return savedUser;
    }

    @Test
    void 管理者向け更新でユーザー名とメールアドレスと権限を更新できる() {
        User savedUser = createUser("Before Update");

        User updateUser = User.builder()
                .id(savedUser.getId())
                .name("After Update")
                .email("updated-" + UUID.randomUUID() + "@example.com")
                .role("admin")
                .build();

        userRepository.updateForAdmin(updateUser);

        User updatedUser = userRepository.findById(savedUser.getId())
                .orElseThrow();

        assertThat(updatedUser.getName()).isEqualTo("After Update");
        assertThat(updatedUser.getEmail()).isEqualTo(updateUser.getEmail());
        assertThat(updatedUser.getRole()).isEqualTo("admin");

        // 管理者更新ではパスワードやリマインド設定を変更しない
        assertThat(updatedUser.getPasswordDigest()).isEqualTo("test-password");
        assertThat(updatedUser.getRemindMinutesAgo()).isEqualTo(10);
        assertThat(updatedUser.getRemindEnabled()).isTrue();
    }

    @Test
    void 最終通知日時を更新できる() {
        User savedUser = createUser("Reminder Test");

        LocalDateTime remindedAt =
                LocalDateTime.of(2026, 11, 23, 10, 30);

        int result = userRepository.updateLastRemindedAt(
                savedUser.getId(),
                remindedAt
        );

        assertThat(result).isEqualTo(1);

        LocalDateTime actual = jdbcTemplate.queryForObject(
                "SELECT last_reminded_at FROM users WHERE id = ?",
                LocalDateTime.class,
                savedUser.getId()
        );

        assertThat(actual).isEqualTo(remindedAt);
    }
}
