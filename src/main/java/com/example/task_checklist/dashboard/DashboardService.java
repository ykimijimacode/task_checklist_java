package com.example.task_checklist.dashboard;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.dashboard.dto.DashboardMapper;
import com.example.task_checklist.dashboard.dto.DashboardTaskItem;
import com.example.task_checklist.dashboard.dto.DashboardView;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@Service
public class DashboardService {

    private static final int OVERDUE_LIMIT = 5;

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final DashboardMapper dashboardMapper;
    private final Clock clock;

    public DashboardService(TaskRepository taskRepository, UserRepository userRepository,
            DashboardMapper dashboardMapper, Clock clock) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.dashboardMapper = dashboardMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public DashboardView getDashboard(Long userId) {

        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();

        // 今日のタスク
        List<Task> todayTasks = taskRepository.findDashboardTodayTasks(userId, today);

        // 期限超過タスク（最大5件）
        List<Task> overdueTasks = taskRepository.findDashboardOverdueTasks(userId, today, OVERDUE_LIMIT);

        // 期限超過の総件数
        int overdueCount = taskRepository.countDashboardOverdueTasks(userId, today);

        // 次のリマインド時刻
        User user = userRepository.findById(userId).orElseThrow();

        // 表示用DTOに変換
        List<DashboardTaskItem> todayItems = dashboardMapper.toTaskItems(todayTasks, today, now);

        List<DashboardTaskItem> overdueItems = dashboardMapper.toTaskItems(overdueTasks, today, now);

        return new DashboardView(todayItems, overdueItems, overdueCount, getNextRemindTime(user, now));
    }

    private String getNextRemindTime(User user, LocalDateTime now) {

        if (!Boolean.TRUE.equals(user.getRemindEnabled())) {
            return null;
        }

        if (user.getBulkRemindTime() == null) {
            return null;
        }

        LocalDateTime todayRemindAt = LocalDateTime.of(now.toLocalDate(), user.getBulkRemindTime());

        boolean sentToday = user.getLastRemindedAt() != null
                && user.getLastRemindedAt().toLocalDate().equals(now.toLocalDate());

        boolean alreadyPassed = todayRemindAt.isBefore(now);

        if (sentToday || alreadyPassed) {
            todayRemindAt = todayRemindAt.plusDays(1);
        }

        return todayRemindAt.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm"));
    }
}