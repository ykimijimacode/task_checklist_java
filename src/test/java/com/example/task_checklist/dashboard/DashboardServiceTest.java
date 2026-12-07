package com.example.task_checklist.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.task_checklist.dashboard.dto.DashboardMapper;
import com.example.task_checklist.dashboard.dto.DashboardTaskItem;
import com.example.task_checklist.dashboard.dto.DashboardView;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DashboardMapper dashboardMapper;

    @Mock
    private User user;

    @InjectMocks
    private DashboardService dashboardService;

    @Spy
    private Clock clock = Clock.fixed(
            Instant.parse("2026-11-01T00:00:00+09:00"),
            ZoneId.of("Asia/Tokyo")
    );

    private Long userId;

    private List<com.example.task_checklist.task.Task> todayTasks;
    private List<com.example.task_checklist.task.Task> overdueTasks;

    private List<DashboardTaskItem> todayItems;
    private List<DashboardTaskItem> overdueItems;

    @BeforeEach
    void setUp() {
        userId = 1L;

        todayTasks = new ArrayList<>();
        overdueTasks = new ArrayList<>();

        todayItems = List.of(
                new DashboardTaskItem(
                        "1", "今日のタスク", "10:00", false, "0日前"
                )
        );

        overdueItems = List.of(
                new DashboardTaskItem(
                        "2", "期限超過タスク", "09:00", true, "2日前"
                )
        );
    }

    @Test
    void ダッシュボードを取得した場合_表示用DTOにまとめて返す() {
        LocalDate today = LocalDate.now(clock);

        when(taskRepository.findDashboardTodayTasks(userId, today))
                .thenReturn(todayTasks);

        when(taskRepository.findDashboardOverdueTasks(userId, today, 5))
                .thenReturn(overdueTasks);

        when(taskRepository.countDashboardOverdueTasks(userId, today))
                .thenReturn(3);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(dashboardMapper.toTaskItems(
                same(todayTasks), eq(today), any(LocalDateTime.class)))
                .thenReturn(todayItems);

        when(dashboardMapper.toTaskItems(
                same(overdueTasks), eq(today), any(LocalDateTime.class)))
                .thenReturn(overdueItems);

        when(user.getRemindEnabled()).thenReturn(false);

        DashboardView result = dashboardService.getDashboard(userId);

        assertThat(result.todayTasks()).isSameAs(todayItems);
        assertThat(result.overdueTasks()).isSameAs(overdueItems);
        assertThat(result.overdueCount()).isEqualTo(3);
        assertThat(result.nextRemindTime()).isNull();

        verify(taskRepository).findDashboardTodayTasks(userId, today);
        verify(taskRepository).findDashboardOverdueTasks(userId, today, 5);
        verify(taskRepository).countDashboardOverdueTasks(userId, today);
        verify(userRepository).findById(userId);
    }

    @Test
    void 今日すでにリマインドを送信している場合_翌日の時刻を返す() {
        LocalDate today = LocalDate.now(clock);

        when(taskRepository.findDashboardTodayTasks(eq(userId), any(LocalDate.class)))
                .thenReturn(todayTasks);

        when(taskRepository.findDashboardOverdueTasks(
                eq(userId), any(LocalDate.class), eq(5)))
                .thenReturn(overdueTasks);

        when(taskRepository.countDashboardOverdueTasks(eq(userId), any(LocalDate.class)))
                .thenReturn(0);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(dashboardMapper.toTaskItems(
                anyList(), any(LocalDate.class), any(LocalDateTime.class)))
                .thenReturn(todayItems)
                .thenReturn(overdueItems);

        when(user.getRemindEnabled()).thenReturn(true);
        when(user.getBulkRemindTime()).thenReturn(LocalTime.of(9, 30));

        // 今日送信済み
        when(user.getLastRemindedAt()).thenReturn(today.atTime(8, 0));

        DashboardView result = dashboardService.getDashboard(userId);

        String expected = today.plusDays(1)
                .atTime(9, 30)
                .format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm"));

        assertThat(result.nextRemindTime()).isEqualTo(expected);
    }

    @Test
    void リマインドが無効の場合_次のリマインド時刻を返さない() {
        when(taskRepository.findDashboardTodayTasks(eq(userId), any(LocalDate.class)))
                .thenReturn(todayTasks);

        when(taskRepository.findDashboardOverdueTasks(
                eq(userId), any(LocalDate.class), eq(5)))
                .thenReturn(overdueTasks);

        when(taskRepository.countDashboardOverdueTasks(eq(userId), any(LocalDate.class)))
                .thenReturn(0);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(dashboardMapper.toTaskItems(
                anyList(), any(LocalDate.class), any(LocalDateTime.class)))
                .thenReturn(todayItems)
                .thenReturn(overdueItems);

        when(user.getRemindEnabled()).thenReturn(false);

        DashboardView result = dashboardService.getDashboard(userId);

        assertThat(result.nextRemindTime()).isNull();
    }

    @Test
    void 一括リマインド時刻が未設定の場合_次のリマインド時刻を返さない() {
        when(taskRepository.findDashboardTodayTasks(eq(userId), any(LocalDate.class)))
                .thenReturn(todayTasks);

        when(taskRepository.findDashboardOverdueTasks(
                eq(userId), any(LocalDate.class), eq(5)))
                .thenReturn(overdueTasks);

        when(taskRepository.countDashboardOverdueTasks(eq(userId), any(LocalDate.class)))
                .thenReturn(0);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(dashboardMapper.toTaskItems(
                anyList(), any(LocalDate.class), any(LocalDateTime.class)))
                .thenReturn(todayItems)
                .thenReturn(overdueItems);

        when(user.getRemindEnabled()).thenReturn(true);
        when(user.getBulkRemindTime()).thenReturn(null);

        DashboardView result = dashboardService.getDashboard(userId);

        assertThat(result.nextRemindTime()).isNull();
    }
}