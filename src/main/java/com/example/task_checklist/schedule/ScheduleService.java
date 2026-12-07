package com.example.task_checklist.schedule;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.task.dto.TaskForm;

@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final TaskRepository taskRepository;

    public ScheduleService(ScheduleRepository scheduleRepository, TaskRepository taskRepository) {
        this.scheduleRepository = scheduleRepository;
        this.taskRepository = taskRepository;
    }

    /**
     * Scheduleの取得
     */
    public List<Schedule> findByIdAndUserId(Long id, Long userId) {
        return scheduleRepository.findByIdAndUserId(id, userId);
    }

    /**
     * Scheduleの新規登録・更新
     */
    @Transactional
    public Schedule upsert(Schedule schedule, Long userId) {

        // cycle_valueの空文字を除去
        normalizeSchedule(schedule);

        // 新規登録
        if (schedule.getId() == null) {

            schedule.setUserId(userId);

            scheduleRepository.save(schedule);

            return schedule;
        }

        // 更新対象を取得（ユーザー所有確認）
        Schedule existing = scheduleRepository.findByIdAndUserId(schedule.getId(), userId).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // 更新可能な項目を設定
        existing.setCycleType(schedule.getCycleType());
        existing.setCycleValue(schedule.getCycleValue());
        existing.setStartDate(schedule.getStartDate());
        existing.setEndDate(schedule.getEndDate());
        existing.setHolidayCancel(schedule.getHolidayCancel());

        scheduleRepository.update(existing);

        return existing;
    }

    @Transactional
    public boolean detachSchedule(Long userId, Long scheduleId, TaskForm taskForm) {
        Optional<Schedule> schedule = scheduleRepository.findByIdAndUserId(scheduleId, userId).stream().findFirst();

        if (!schedule.isPresent()) {
            return false;
        }

        calculateRemindAt(taskForm);

        // スケジュールに属するタスクをすべて通常タスクに変更
        taskRepository.detachAllByScheduleId(scheduleId, userId, taskForm);

        // スケジュールにタスクが残っていなければ論理削除
        if (!taskRepository.existsByScheduleId(scheduleId, userId)) {
            scheduleRepository.deleteById(scheduleId, userId);
        }

        return true;
    }

    @Transactional
    public boolean deleteSchedule(Long userId, Long scheduleId) {

        Optional<Schedule> schedule = scheduleRepository.findByIdAndUserId(scheduleId, userId).stream().findFirst();

        if (!schedule.isPresent()) {
            return false;
        }

        // スケジュールを論理削除
        scheduleRepository.deleteById(scheduleId, userId);

        taskRepository.deleteAllByScheduleId(scheduleId, userId);

        return true;
    }

    /**
     * Scheduleパラメータの正規化
     */
    private void normalizeSchedule(Schedule schedule) {

        String[] cycleValue = schedule.getCycleValue();

        if (cycleValue == null) {
            return;
        }

        schedule.setCycleValue(
                Arrays.stream(cycleValue).filter(value -> value != null && !value.isBlank()).toArray(String[]::new));
    }

    private void calculateRemindAt(TaskForm task) {

        if (!Boolean.TRUE.equals(task.getRemindEnabled())) {
            task.setRemindAt(null);
            return;
        }

        LocalTime dueTime = task.getDueTime() != null ? task.getDueTime() : LocalTime.of(23, 59);

        LocalDateTime dueDateTime = LocalDateTime.of(task.getTaskDate(), dueTime);

        int minutesBefore = task.getRemindMinutesBefore() != null ? task.getRemindMinutesBefore() : 0;

        task.setRemindAt(dueDateTime.minusMinutes(minutesBefore));
    }
}