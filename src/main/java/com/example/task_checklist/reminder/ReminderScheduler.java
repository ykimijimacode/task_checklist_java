package com.example.task_checklist.reminder;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReminderScheduler {

    private final ReminderService reminderService;

    public ReminderScheduler(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Tokyo")
    public void sendReminders() {
        reminderService.sendReminders();
    }
}