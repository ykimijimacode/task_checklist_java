package com.example.task_checklist.task;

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
import com.example.task_checklist.task.dto.TaskMapper;

@Controller
@RequestMapping("/user/task")
public class TaskController {

    private final TaskService taskService;

    private final TaskMapper taskMapper;

    private static final int PER_PAGE = 10;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "") String title, @RequestParam(required = false) Boolean completed,
            @RequestParam(name = "date_from", required = false) LocalDate dateFrom,
            @RequestParam(name = "date_to", required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "1") int page, @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        Long userId = userDetails.getId();

        // 検索条件に一致するタスク数
        int totalCount = taskService.countForList(userId, title, completed, dateFrom, dateTo);

        Meta.Builder builder = Meta.builder(page, totalCount, PER_PAGE);

        List<Task> tasks = taskService.findForList(userId, title, completed, dateFrom, dateTo, PER_PAGE,
                builder.offset());

        Meta meta = builder.build("/user/task/list");

        // タスク一覧
        model.addAttribute("tasks", tasks.stream().map(taskMapper::toListItem).toList());

        // 検索条件
        model.addAttribute("title", title);
        model.addAttribute("completed", completed);
        model.addAttribute("dateFrom", dateFrom);
        model.addAttribute("dateTo", dateTo);

        Map<String, Object> paginationParams = new LinkedHashMap<>();
        paginationParams.put("title", title);
        paginationParams.put("completed", completed);
        paginationParams.put("date_from", dateFrom);
        paginationParams.put("date_to", dateTo);
        model.addAttribute("paginationParams", paginationParams);

        // ページ情報
        model.addAttribute("meta", meta);

        return "user/task/list";
    }

    @GetMapping("/calendar")
    public String calender(Model model) {
        return "user/task/calendar";
    }
}
