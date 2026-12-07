package com.example.task_checklist.remind_history;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.remind_history.dto.RemindHistory;
import com.example.task_checklist.remind_history.dto.RemindHistoryForm;
import com.example.task_checklist.remind_history.dto.RemindHistoryMapper;

@RestController
@RequestMapping("/api/v1/remind_histories")
public class RemindHistoriesApiController {

    private final RemindHistoryService remindHistoryService;
    private final RemindHistoryMapper remindHistoryMapper;

    public RemindHistoriesApiController(
            RemindHistoryService remindHistoryService,
            RemindHistoryMapper remindHistoryMapper) {

        this.remindHistoryService = remindHistoryService;
        this.remindHistoryMapper = remindHistoryMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<RemindHistoryForm> show(@PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        RemindHistory remindHistory =
                remindHistoryService.findByIdAndUserId(id, userDetails.getId());

        RemindHistoryForm item = remindHistoryMapper.toForm(remindHistory);

        return ResponseEntity.ok(item);
    }
}