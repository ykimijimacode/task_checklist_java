package com.example.task_checklist.reminder;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.task_checklist.remind_history.RemindHistoryRepository;
import com.example.task_checklist.remind_history.dto.RemindHistory;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;
import com.example.task_checklist.user.UserRepository;

@Service
public class ReminderService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final ReminderMailService reminderMailService;
    private final RemindHistoryRepository remindHistoryRepository;
    private final Clock clock;

    @Value("${app.front.url}")
    private String frontendUrl;

    public ReminderService(UserRepository userRepository, TaskRepository taskRepository,
            ReminderMailService reminderMailService, RemindHistoryRepository remindHistoryRepository,
            Clock clock) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.reminderMailService = reminderMailService;
        this.remindHistoryRepository = remindHistoryRepository;
        this.clock = clock;
    }

    public void sendReminders() {
        sendTaskReminders();
        sendBulkReminders();
    }

    private void sendTaskReminders() {
        LocalDateTime now = LocalDateTime.now(clock);

        List<TaskReminderTarget> targets = taskRepository.findTaskReminderTargets(now.minusSeconds(30),
                now.plusSeconds(30));
        Map<Long, List<TaskReminderTarget>> groupedTargets = targets.stream()
                .collect(Collectors.groupingBy(TaskReminderTarget::getUserId));

        for (List<TaskReminderTarget> userTasks : groupedTargets.values()) {

            TaskReminderTarget first = userTasks.get(0);

            List<Long> taskIds = userTasks.stream().map(TaskReminderTarget::getTaskId).toList();

            String date = first.getRemindAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm"));

            String subject = "タスク リマインド（" + date + "）";

            String body = createTaskReminderBody(userTasks);

            // メール送信
            reminderMailService.sendReminder(first.getEmail(), subject, body);

            // 送信履歴
            RemindHistory history = RemindHistory.builder().userId(first.getUserId()).sentAt(now).subject(subject)
                    .body(body).taskIds(taskIds).build();

            remindHistoryRepository.save(history);

            // 送信済み時刻を更新
            taskRepository.updateLastRemindedAt(taskIds, now);
        }
    }

    private String createTaskReminderBody(List<TaskReminderTarget> tasks) {
        StringBuilder body = new StringBuilder();

        body.append("REMINDER APP からのお知らせです。\n\n");
        body.append("以下の登録されているタスクの期日が近づいています。\n\n");

        for (TaskReminderTarget task : tasks) {
            body.append("・").append(task.getTitle()).append("\n");
            body.append("  期日：").append(getDueTimeDisplay(task.toTask())).append("\n");
        }

        body.append("\n");
        body.append("タスクの確認・更新はこちらから行えます。\n");
        body.append(getTaskListUrl()).append("\n\n");
        body.append("※このメールはリマインド設定が有効な方に自動送信されています。");

        return body.toString();
    }

    private void sendBulkReminders() {

        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();
        LocalTime currentTime = now.toLocalTime();

        LocalTime from = currentTime.minusSeconds(30);
        LocalTime to = currentTime.plusSeconds(30);

        List<User> users = userRepository.findBulkRemindTargets(from, to, today.atStartOfDay());

        for (User user : users) {

            List<Task> overdueTasks = taskRepository.findOverdueTasks(user.getId(), today, currentTime);

            List<Task> todayTasks = taskRepository.findTodayTasks(user.getId(), today, currentTime);

            // 対象タスクがなければ、このユーザーだけスキップ
            if (overdueTasks.isEmpty() && todayTasks.isEmpty()) {
                continue;
            }

            String subject = "タスク リマインド（" + today.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")) + "）";

            String body = createBulkReminderBody(overdueTasks, todayTasks);

            // メール送信
            reminderMailService.sendReminder(user.getEmail(), subject, body);

            // 送信履歴登録（一括通知ではtaskIdsはNULL）
            RemindHistory history = RemindHistory.builder().userId(user.getId()).sentAt(now).subject(subject).body(body)
                    .taskIds(null).build();

            remindHistoryRepository.save(history);

            // ユーザーの送信済み時刻を更新
            userRepository.updateLastRemindedAt(user.getId(), now);
        }
    }

    private String createBulkReminderBody(List<Task> overdueTasks, List<Task> todayTasks) {

        StringBuilder body = new StringBuilder();

        body.append("REMINDER APP からのお知らせです。\n\n");
        body.append("以下の登録されているタスクが、期日を過ぎても未完了の状態になっています。\n\n");

        if (!overdueTasks.isEmpty()) {
            body.append("■ 期日超過のタスク\n");

            for (Task task : overdueTasks) {
                body.append("・").append(task.getTitle()).append("\n");
                body.append("  期日：").append(getDueTimeDisplay(task)).append("\n");
            }

            body.append("\n");
        }

        if (!todayTasks.isEmpty()) {
            body.append("以下の登録されているタスクが、本日期日のまま未完了になっています。\n\n");
            body.append("■ 本日期日のタスク\n");

            for (Task task : todayTasks) {
                body.append("・").append(task.getTitle()).append("\n");
                body.append("  期日：").append(getDueTimeDisplay(task)).append("\n");
            }

            body.append("\n");
        }

        body.append("タスクの確認・更新はこちらから行えます。\n");
        body.append(getTaskListUrl()).append("\n\n");
        body.append("※このメールはリマインド設定が有効な方に自動送信されています。");

        return body.toString();
    }

    private String getDueTimeDisplay(Task task) {
        LocalDateTime dueDateTime;

        if (task.getDueTime() == null) {
            // 終日タスク
            dueDateTime = task.getTaskDate().atTime(23, 59);

            return dueDateTime.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日（終日）"));
        }

        // 時刻指定あり
        dueDateTime = task.getTaskDate().atTime(task.getDueTime());

        return dueDateTime.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm"));
    }

    private String getTaskListUrl() {
        return frontendUrl + "/user/task/list";
    }
}