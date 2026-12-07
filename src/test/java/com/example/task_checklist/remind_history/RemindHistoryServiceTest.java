package com.example.task_checklist.remind_history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.remind_history.dto.RemindHistory;

@ExtendWith(MockitoExtension.class)
class RemindHistoryServiceTest {

    @Mock
    private RemindHistoryRepository remindHistoryRepository;

    @InjectMocks
    private RemindHistoryService remindHistoryService;

    private RemindHistory history;

    @BeforeEach
    void setUp() {
        history = RemindHistory.builder()
                .id(1L)
                .userId(10L)
                .sentAt(LocalDateTime.of(2026, 12, 3, 10, 30))
                .subject("テストリマインド")
                .body("テスト本文です。")
                .taskIds(List.of(100L, 200L))
                .build();
    }

    @Test
    void 履歴が存在する場合_IDとユーザーIDを指定して取得できる() {
        when(remindHistoryRepository.findByIdAndUserId(1L, 10L))
                .thenReturn(Optional.of(history));

        RemindHistory result =
                remindHistoryService.findByIdAndUserId(1L, 10L);

        assertThat(result).isEqualTo(history);

        verify(remindHistoryRepository)
                .findByIdAndUserId(1L, 10L);
    }

    @Test
    void 履歴が存在しない場合_404になる() {
        when(remindHistoryRepository.findByIdAndUserId(999L, 10L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> remindHistoryService.findByIdAndUserId(999L, 10L))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.NOT_FOUND));

        verify(remindHistoryRepository)
                .findByIdAndUserId(999L, 10L);
    }

    @Test
    void 他ユーザーの履歴の場合_404になる() {
        when(remindHistoryRepository.findByIdAndUserId(1L, 20L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> remindHistoryService.findByIdAndUserId(1L, 20L))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.NOT_FOUND));

        verify(remindHistoryRepository)
                .findByIdAndUserId(1L, 20L);
    }

    @Test
    void 検索条件とページ情報を指定した場合_一覧を取得できる() {
        LocalDate dateFrom = LocalDate.of(2026, 12, 1);
        LocalDate dateTo = LocalDate.of(2026, 12, 3);

        List<RemindHistory> expected = List.of(history);

        when(remindHistoryRepository.findForList(
                10L, "リマインド", dateFrom, dateTo,
                RemindHistory.PER_PAGE, 2))
                .thenReturn(expected);

        List<RemindHistory> result = remindHistoryService.findForList(
                10L, "リマインド", dateFrom, dateTo, 2, 10);

        assertThat(result).isEqualTo(expected);

        verify(remindHistoryRepository).findForList(
                10L, "リマインド", dateFrom, dateTo,
                RemindHistory.PER_PAGE, 2);
    }

    @Test
    void 検索条件を指定した場合_該当する件数を取得できる() {
        LocalDate dateFrom = LocalDate.of(2026, 12, 1);
        LocalDate dateTo = LocalDate.of(2026, 12, 3);

        when(remindHistoryRepository.countForList(
                10L, "リマインド", dateFrom, dateTo))
                .thenReturn(5);

        int result = remindHistoryService.countForList(
                10L, "リマインド", dateFrom, dateTo);

        assertThat(result).isEqualTo(5);

        verify(remindHistoryRepository).countForList(
                10L, "リマインド", dateFrom, dateTo);
    }
}