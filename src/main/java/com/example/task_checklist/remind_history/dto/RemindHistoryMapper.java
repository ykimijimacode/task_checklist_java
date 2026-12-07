package com.example.task_checklist.remind_history.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

@Component
public class RemindHistoryMapper {

    private static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm");

    public RemindHistoryForm toForm(RemindHistory remindHistory) {
        return new RemindHistoryForm(
                String.valueOf(remindHistory.getId()),
                convertDatetimeString(remindHistory.getSentAt()),
                remindHistory.getSubject(),
                remindHistory.getBody()
        );
    }

    private String convertDatetimeString(LocalDateTime time) {
        if (time == null) {
            return null;
        }

        return time.format(DATETIME_FORMATTER);
    }
}