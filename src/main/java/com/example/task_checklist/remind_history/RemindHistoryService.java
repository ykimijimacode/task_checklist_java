package com.example.task_checklist.remind_history;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.remind_history.dto.RemindHistory;

@Service
public class RemindHistoryService {

    private final RemindHistoryRepository remindHistoryRepository;


    public RemindHistoryService(RemindHistoryRepository remindHistoryRepository) {
        this.remindHistoryRepository = remindHistoryRepository;
    }

    public RemindHistory findByIdAndUserId(Long id, Long userId) {

        RemindHistory remindHistory = remindHistoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return remindHistory;
    }

    @Transactional(readOnly = true)
    public List<RemindHistory> findForList(Long userId, String subject, LocalDate dateFrom, LocalDate dateTo,
            int offset, int perPage) {
        return remindHistoryRepository.findForList(userId, subject, dateFrom, dateTo, perPage, offset);
    }

    public int countForList(Long userId, String subject, LocalDate dateFrom, LocalDate dateTo) {

        return remindHistoryRepository.countForList(userId, subject, dateFrom, dateTo);
    }
}