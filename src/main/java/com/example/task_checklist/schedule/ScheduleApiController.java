package com.example.task_checklist.schedule;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.schedule.dto.ScheduleForm;
import com.example.task_checklist.schedule.dto.ScheduleMapper;
import com.example.task_checklist.service.schedule.ScheduleExpander;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskService;

@RestController
@RequestMapping("/api/v1/schedules")
public class ScheduleApiController {

    private final ScheduleService scheduleService;
    private final ScheduleExpander scheduleExpander;
    private final ScheduleMapper scheduleMapper;
    private final TaskService taskService;

    public ScheduleApiController(ScheduleService scheduleService, ScheduleExpander scheduleExpander,
            ScheduleMapper scheduleMapper, TaskService taskService) {
        this.scheduleService = scheduleService;
        this.scheduleExpander = scheduleExpander;
        this.scheduleMapper = scheduleMapper;
        this.taskService = taskService;
    }

    // スケジュール1件取得
    @GetMapping("/{id}")
    public ScheduleForm show(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails) {

        Schedule schedule = scheduleService.findByIdAndUserId(id, userDetails.getId()).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return scheduleMapper.toForm(schedule);
    }

    // 新規スケジュール作成
    @PostMapping
    public ResponseEntity<ScheduleExpandResult> create(@RequestBody ScheduleExpandRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        ScheduleExpandResult result = scheduleExpander.expand(userDetails.getId(),
                scheduleMapper.toEntity(request.getSchedule()), request.getTask(),
                findBaseTask(request.getTask().getId(), userDetails.getId()));

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // スケジュール更新
    @PutMapping("/{id}")
    public ResponseEntity<ScheduleExpandResult> update(@PathVariable Long id,
            @RequestBody ScheduleExpandRequest request, @AuthenticationPrincipal CustomUserDetails userDetails) {

        boolean hasCycleType = Optional.ofNullable(request.getSchedule()).map(ScheduleForm::getCycleType)
                .filter(cycleType -> !cycleType.isEmpty()).isPresent();
        if (hasCycleType) {
            Schedule schedule = scheduleMapper.toEntity(request.getSchedule());
            schedule.setId(id);
            ScheduleExpandResult result = scheduleExpander.expand(userDetails.getId(), schedule, request.getTask(),
                    findBaseTask(request.getTask().getId(), userDetails.getId()));

            return ResponseEntity.ok(result);
        }
        boolean success = scheduleService.detachSchedule(userDetails.getId(), id, request.getTask());

        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long userId = userDetails.getId();

        boolean success = scheduleService.deleteSchedule(userId, id);

        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    private Task findBaseTask(Long baseTaskId, Long userId) {

        if (baseTaskId == null) {
            return null;
        }

        return taskService.findByIdAndUserId(baseTaskId, userId);
    }
}