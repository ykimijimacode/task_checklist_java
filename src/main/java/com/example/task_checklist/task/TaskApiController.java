package com.example.task_checklist.task;

import java.util.List;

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

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.task.dto.TaskCalendarEvent;
import com.example.task_checklist.task.dto.TaskDetailView;
import com.example.task_checklist.task.dto.TaskForm;
import com.example.task_checklist.task.dto.TaskMapper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskApiController {

    private final TaskService taskService;

    private final TaskMapper taskMapper;

    public TaskApiController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @GetMapping("/calendar_event")
    public List<TaskCalendarEvent> calendarEvent(@AuthenticationPrincipal CustomUserDetails userDetails) {

        List<Task> tasks = taskService.findCalendarEvents(userDetails.getId());
        return tasks.stream().map(taskMapper::toCalendarEvent).toList();
    }

    @PostMapping
    public ResponseEntity<TaskCalendarEvent> create(
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Task task = taskService.createTask(request.getTask(), userDetails.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(taskMapper.toCalendarEvent(task));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDetailView> show(@PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Task task = taskService.findByIdAndUserId(id, userDetails.getId());

        return ResponseEntity.ok(taskMapper.toDetailItem(task));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (request.getSchedule() != null) {
            taskService.detachSchedule(id, request.getTask(), userDetails.getId());
        } else {
            taskService.updateTask(id, request.getTask(), userDetails.getId());
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails) {

        taskService.deleteTask(id, userDetails.getId());

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable Long id, @RequestBody TaskForm request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        taskService.updateCompleted(id, userDetails.getId(), request.getCompleted());

        return ResponseEntity.ok().build();
    }
}