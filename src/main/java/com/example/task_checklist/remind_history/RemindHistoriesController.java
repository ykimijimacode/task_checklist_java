package com.example.task_checklist.remind_history;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.meta.Meta;
import com.example.task_checklist.remind_history.dto.RemindHistory;
import com.example.task_checklist.remind_history.dto.RemindHistoryForm;
import com.example.task_checklist.remind_history.dto.RemindHistoryMapper;

@Controller
@RequestMapping("/user/remind-history")
public class RemindHistoriesController {

    private final RemindHistoryService remindHistoryService;
    private final RemindHistoryMapper remindHistoryMapper;

    private static final int PER_PAGE = RemindHistory.PER_PAGE;

    public RemindHistoriesController(RemindHistoryService remindHistoryService,
            RemindHistoryMapper remindHistoryMapper) {

        this.remindHistoryService = remindHistoryService;
        this.remindHistoryMapper = remindHistoryMapper;
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String subject,
            @RequestParam(name = "date_from", required = false) LocalDate dateFrom,
            @RequestParam(name = "date_to", required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "1") int page, @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long userId = userDetails.getId();

        int totalCount = remindHistoryService.countForList(userId, subject, dateFrom, dateTo);

        Meta.Builder builder = Meta.builder(page, totalCount, PER_PAGE);

        List<RemindHistory> remindHistories = remindHistoryService.findForList(userId, subject, dateFrom, dateTo,
                builder.offset(), PER_PAGE);

        List<RemindHistoryForm> items = remindHistories.stream().map(remindHistoryMapper::toForm).toList();
        Meta meta = builder.build("/user/remind-history/list");

        model.addAttribute("histories", items);

        // 検索条件
        model.addAttribute("subject", subject);
        model.addAttribute("dateFrom", dateFrom);
        model.addAttribute("dateTo", dateTo);

        Map<String, Object> paginationParams = new LinkedHashMap<>();
        paginationParams.put("subject", subject);
        paginationParams.put("date_from", dateFrom);
        paginationParams.put("date_to", dateTo);
        model.addAttribute("paginationParams", paginationParams);
        // ページ情報
        model.addAttribute("meta", meta);

        return "user/remind_history/list";
    }

}