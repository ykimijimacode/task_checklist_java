package com.example.task_checklist.service.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.task.dto.TaskForm;
import com.example.task_checklist.holiday.BusinessCalendarHolidayService;
import com.example.task_checklist.holiday.HolidayService;
import com.example.task_checklist.schedule.CycleType;
import com.example.task_checklist.schedule.ScheduleExpandResult;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.schedule.ScheduleService;
import com.example.task_checklist.schedule.dto.Schedule;

@Service
public class ScheduleExpander {

	private final ScheduleService scheduleService;
	private final TaskRepository taskRepository;

	public ScheduleExpander(ScheduleService scheduleService, TaskRepository taskRepository) {

		this.scheduleService = scheduleService;
		this.taskRepository = taskRepository;
	}

	/**
	 * Scheduleの保存とTaskの展開
	 */
	@Transactional
	public ScheduleExpandResult expand(Long userId, Schedule scheduleParams, TaskForm taskParams, Task baseTask) {

		// Scheduleのルールを取得
		HolidayService holidayService = new BusinessCalendarHolidayService();
		ScheduleRule rule = ScheduleRuleFactory.build(CycleType.fromValue(scheduleParams.getCycleType()),
				scheduleParams.getStartDate(), scheduleParams.getEndDate(),
				convertCycleValue(scheduleParams.getCycleValue()),
				Boolean.TRUE.equals(scheduleParams.getHolidayCancel()), holidayService);

		// 生成対象の日付一覧
		List<LocalDate> dates = rule.dates();

		// Scheduleを保存・更新
		Schedule schedule = scheduleService.upsert(scheduleParams, userId);
		// 既存Taskを取得
		List<Task> existingTasks = new ArrayList<>();

		if (baseTask != null && baseTask.getScheduleId() == null) {
			existingTasks = List.of(baseTask);
		} else if (baseTask != null) {
			existingTasks = taskRepository.findByScheduleIdAndUserId(baseTask.getScheduleId(), userId);
		}

		// task_dateをキーにしたMap
		Map<LocalDate, Task> taskMap = new HashMap<>();

		for (Task task : existingTasks) {
			taskMap.put(task.getTaskDate(), task);
		}

		Set<LocalDate> dateSet = new HashSet<>(dates);

		List<Task> resultTasks = new ArrayList<>();

		// 4. 不要になったタスクを削除
		for (Map.Entry<LocalDate, Task> entry : taskMap.entrySet()) {
			if (!dateSet.contains(entry.getKey())) {
				Task task = entry.getValue();

				taskRepository.deleteById(task.getId(), userId);
			}
		}

		// 5. 既存タスクを更新
		for (LocalDate date : dates) {
			Task existingTask = taskMap.get(date);

			if (existingTask != null) {
				updateTask(existingTask, schedule, taskParams, userId);

				resultTasks.add(existingTask);
			}
		}

		// 6. 新しい日付のタスクを作成
		for (LocalDate date : dates) {
			if (!taskMap.containsKey(date)) {
				Task task = createTask(schedule, date, taskParams, userId);

				resultTasks.add(task);
			}
		}

		return new ScheduleExpandResult(schedule, resultTasks);
	}

	private void updateTask(Task task, Schedule schedule, TaskForm form, Long userId) {

		// Rails版ではidとtask_dateを除外して更新している。
		// task_dateは既存の日付を維持する。
		task.setScheduleId(schedule.getId());
		task.setUserId(userId);

		task.setTitle(form.getTitle());
		task.setBody(form.getBody());
		task.setStartTime(form.getStartTime());
		task.setDueTime(form.getDueTime());
		task.setRemindEnabled(form.getRemindEnabled());
		task.setRemindMinutesBefore(form.getRemindMinutesBefore());
		calculateRemindAt(task);

		taskRepository.update(task);
	}

	private Task createTask(Schedule schedule, LocalDate date, TaskForm form, Long userId) {

		Task task = Task.builder().userId(userId).scheduleId(schedule.getId()).taskDate(date).title(form.getTitle())
				.body(form.getBody()).startTime(form.getStartTime()).dueTime(form.getDueTime())
				.remindEnabled(form.getRemindEnabled()).remindMinutesBefore(form.getRemindMinutesBefore())
				.completed(false).build();
		calculateRemindAt(task);

		taskRepository.save(task);

		return task;
	}

	/**
	 * cycle_valueを数値に変換
	 */
	private List<Integer> convertCycleValue(String[] values) {

		if (values == null) {
			return List.of();
		}

		return java.util.Arrays.stream(values).filter(value -> value != null && !value.isBlank()).map(Integer::parseInt)
				.toList();
	}

	private void calculateRemindAt(Task task) {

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