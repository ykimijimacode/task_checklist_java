
package com.example.task_checklist.remind_history;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.remind_history.dto.RemindHistory;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@SpringBootTest
@Transactional
class RemindHistoryRepositoryTest {

    @Autowired
    private RemindHistoryRepository remindHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    private Long userId;
    private Long otherUserId;

    @BeforeEach
    void setUp() {
        userId = createUser("remind-history-test");
        otherUserId = createUser("remind-history-other");
    }

    private Long createUser(String prefix) {

        String email = prefix + "-" + UUID.randomUUID() + "@example.com";

        User user = User.builder()
                .name("テストユーザー")
                .email(email)
                .passwordDigest("password")
                .role("user")
                .build();

        userRepository.save(user);

        return userRepository.findByEmail(email)
                .orElseThrow()
                .getId();
    }

    private RemindHistory createHistory(Long targetUserId, List<Long> taskIds) {
        return RemindHistory.builder()
                .userId(targetUserId)
                .sentAt(LocalDateTime.of(2026, 12, 3, 10, 30))
                .subject("テストリマインド")
                .body("テスト本文です。")
                .taskIds(taskIds)
                .build();
    }

    private RemindHistory createHistory(
            Long targetUserId,
            LocalDateTime sentAt,
            String subject,
            List<Long> taskIds) {

        return RemindHistory.builder()
                .userId(targetUserId)
                .sentAt(sentAt)
                .subject(subject)
                .body("テスト本文です。")
                .taskIds(taskIds)
                .build();
    }

    @Test
    void 履歴を保存した場合_保存した内容を取得できる() {

        RemindHistory history = createHistory(userId, List.of(10L, 20L, 30L));

        Long id = remindHistoryRepository.save(history);

        assertThat(id).isNotNull();

        RemindHistory result = remindHistoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow();

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getSentAt()).isEqualTo(history.getSentAt());
        assertThat(result.getSubject()).isEqualTo("テストリマインド");
        assertThat(result.getBody()).isEqualTo("テスト本文です。");
        assertThat(result.getTaskIds()).containsExactly(10L, 20L, 30L);
    }

    @Test
    void taskIdsがnullの場合_空リストとして取得できる() {

        RemindHistory history = createHistory(userId, null);

        Long id = remindHistoryRepository.save(history);

        RemindHistory result = remindHistoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow();

        assertThat(result.getTaskIds()).isNotNull().isEmpty();
    }

    @Test
    void 自分の履歴の場合_IDとユーザーIDを指定して取得できる() {

        Long id = remindHistoryRepository.save(
                createHistory(
                        userId,
                        LocalDateTime.of(2026, 12, 3, 10, 30),
                        "自分のリマインド",
                        List.of(10L)));

        RemindHistory result = remindHistoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow();

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getSubject()).isEqualTo("自分のリマインド");
    }

    @Test
    void 他ユーザーの履歴の場合_取得できない() {

        Long id = remindHistoryRepository.save(
                createHistory(
                        otherUserId,
                        LocalDateTime.of(2026, 12, 3, 10, 30),
                        "他ユーザーのリマインド",
                        List.of(20L)));

        assertThat(remindHistoryRepository.findByIdAndUserId(id, userId))
                .isEmpty();
    }

    @Test
    void 存在しないIDを指定した場合_履歴を取得できない() {

        assertThat(remindHistoryRepository.findByIdAndUserId(Long.MAX_VALUE, userId))
                .isEmpty();
    }

    @Test
    void 履歴一覧を取得した場合_自分の履歴のみ取得できる() {

        remindHistoryRepository.save(
                createHistory(
                        userId,
                        LocalDateTime.of(2026, 12, 2, 10, 0),
                        "自分の履歴",
                        null));

        remindHistoryRepository.save(
                createHistory(
                        otherUserId,
                        LocalDateTime.of(2026, 12, 3, 10, 0),
                        "他ユーザーの履歴",
                        null));

        List<RemindHistory> result =
                remindHistoryRepository.findForList(userId, null, null, null, 10, 0);

        assertThat(result)
                .extracting(RemindHistory::getSubject)
                .containsExactly("自分の履歴");
    }

    @Test
    void 件名を指定した場合_部分一致で検索できる() {

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "タスクAのリマインド", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "タスクBのリマインド", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 3, 10, 0), "予定のお知らせ", null));

        List<RemindHistory> result =
                remindHistoryRepository.findForList(userId, "リマ", null, null, 10, 0);

        assertThat(result).hasSize(2)
                .allMatch(history -> history.getSubject().contains("リマ"));
    }

    @Test
    void 件名が空白の場合_絞り込まずに取得できる() {

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "タスクAのリマインド", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "予定のお知らせ", null));

        List<RemindHistory> result =
                remindHistoryRepository.findForList(userId, " ", null, null, 10, 0);

        assertThat(result).hasSize(2);
    }

    @Test
    void 送信日の範囲を指定した場合_範囲内の履歴を取得できる() {

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 11, 30, 23, 59), "範囲外の履歴", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 1, 0, 0), "開始日の履歴", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 3, 23, 59), "終了日の履歴", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 4, 0, 0), "範囲外の履歴", null));

        List<RemindHistory> result = remindHistoryRepository.findForList(
                userId,
                null,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3),
                10,
                0);

        assertThat(result)
                .extracting(RemindHistory::getSubject)
                .containsExactly("終了日の履歴", "開始日の履歴");
    }

    @Test
    void 履歴一覧を取得した場合_送信日時の降順で取得できる() {

        Long firstId = remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "古い履歴", null));

        Long secondId = remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "新しい履歴", null));

        List<RemindHistory> result =
                remindHistoryRepository.findForList(userId, null, null, null, 10, 0);

        assertThat(result)
                .extracting(RemindHistory::getId)
                .containsExactly(secondId, firstId);
    }

    @Test
    void limitとoffsetを指定した場合_取得範囲を指定できる() {

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "1件目", null));

        Long secondId = remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "2件目", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 3, 10, 0), "3件目", null));

        List<RemindHistory> result =
                remindHistoryRepository.findForList(userId, null, null, null, 1, 1);

        assertThat(result)
                .extracting(RemindHistory::getId)
                .containsExactly(secondId);
    }

    @Test
    void 検索条件を指定した場合_一致する履歴件数を取得できる() {

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 1, 10, 0), "タスクAのリマインド", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 2, 10, 0), "タスクBのリマインド", null));

        remindHistoryRepository.save(
                createHistory(userId, LocalDateTime.of(2026, 12, 3, 10, 0), "予定のお知らせ", null));

        remindHistoryRepository.save(
                createHistory(otherUserId, LocalDateTime.of(2026, 12, 2, 10, 0), "タスクCのリマインド", null));

        int count = remindHistoryRepository.countForList(
                userId,
                "リマ",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 2));

        assertThat(count).isEqualTo(2);
    }
}
