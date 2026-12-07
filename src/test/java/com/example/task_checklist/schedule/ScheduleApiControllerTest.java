
package com.example.task_checklist.schedule;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.schedule.dto.Schedule;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;
import com.example.task_checklist.user.User;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class ScheduleApiControllerTest extends AbstractControllerIntegrationTest {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private Clock clock;

    private Long userId;
    private Long otherUserId;
    private CustomUserDetails loginUser;

    @BeforeEach
    void setUp() {
        User user = testDataHelper.createUser("Schedule Test");
        userId = user.getId();

        User otherUser = testDataHelper.createUser("Other User");
        otherUserId = otherUser.getId();
        loginUser = testDataHelper.getLoginUser(user.getEmail());
    }

    private String taskJson(String title, LocalDate date) {
        return """
                {
                  "title": "%s",
                  "body": "test body",
                  "taskDate": "%s",
                  "startTime": "09:00",
                  "dueTime": "10:00",
                  "remindEnabled": false,
                  "remindMinutesBefore": 10
                }
                """.formatted(title, date);
    }

    private String scheduleJson(String cycleType, LocalDate startDate, LocalDate endDate) {

        return """
                {
                  "cycleType": "%s",
                  "cycleValue": [],
                  "holidayCancel": false,
                  "startDate": "%s",
                  "endDate": "%s"
                }
                """.formatted(cycleType, startDate, endDate);
    }

    private String requestJson(String task, String schedule) {

        return """
                {
                  "task": %s,
                  "schedule": %s
                }
                """.formatted(task, schedule);
    }

    private Task createTask(Long ownerId, Long scheduleId, LocalDate date) {
        Task task = Task.builder().userId(ownerId).scheduleId(scheduleId).title("Existing Task").body("Existing body")
                .taskDate(date).startTime(LocalTime.of(9, 0)).dueTime(LocalTime.of(10, 0)).remindEnabled(false)
                .completed(false).build();

        taskRepository.save(task);
        return task;
    }

    private Schedule createSchedule(Long ownerId, LocalDate start, LocalDate end) {
        Schedule schedule = new Schedule();
        schedule.setUserId(ownerId);
        schedule.setCycleType(CycleType.DAILY.getValue());
        schedule.setCycleValue(new String[0]);
        schedule.setStartDate(start);
        schedule.setEndDate(end);
        schedule.setHolidayCancel(false);

        scheduleRepository.save(schedule);
        return schedule;
    }

    @Test
    void createSchedule_createsScheduleAndSevenTasks() throws Exception {
        LocalDate start = LocalDate.now(clock).plusDays(1);
        LocalDate end = start.plusDays(6);

        String request = requestJson(taskJson("New Task", start), scheduleJson(CycleType.DAILY.getName(), start, end));

        MvcResult result = mockMvc.perform(post("/api/v1/schedules").with(user(loginUser)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isCreated()).andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());

        Long scheduleId = response.get("schedule").get("id").asLong();

        // 登録されたScheduleとTaskを確認
        var schedules = scheduleRepository.findByIdAndUserId(scheduleId, userId);

        org.junit.jupiter.api.Assertions.assertEquals(1, schedules.size());

        var tasks = taskRepository.findByScheduleIdAndUserId(scheduleId, userId);

        org.junit.jupiter.api.Assertions.assertEquals(7, tasks.size());
    }

    @Test
    void deleteSchedule_deletesScheduleAndTasks() throws Exception {
        LocalDate date = LocalDate.now(clock).plusDays(1);
        Schedule schedule = createSchedule(userId, date, date.plusDays(2));

        Task task = createTask(userId, schedule.getId(), date);

        mockMvc.perform(delete("/api/v1/schedules/{id}", schedule.getId()).with(user(loginUser)).with(csrf()))
                .andExpect(status().isNoContent());

        org.junit.jupiter.api.Assertions
                .assertTrue(scheduleRepository.findByIdAndUserId(schedule.getId(), userId).isEmpty());

        org.junit.jupiter.api.Assertions.assertTrue(taskRepository.findByIdAndUserId(task.getId(), userId).isEmpty());
    }

    @Test
    void deleteSchedule_cannotDeleteOtherUsersSchedule() throws Exception {
        LocalDate date = LocalDate.now(clock).plusDays(1);
        Schedule schedule = createSchedule(otherUserId, date, date.plusDays(2));

        mockMvc.perform(delete("/api/v1/schedules/{id}", schedule.getId()).with(user(loginUser)).with(csrf()))
                .andExpect(status().isNotFound());

        org.junit.jupiter.api.Assertions.assertEquals(1,
                scheduleRepository.findByIdAndUserId(schedule.getId(), otherUserId).size());
    }

    @Test
    void unauthenticatedRequest_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/api/v1/schedules/1")).andExpect(status().isUnauthorized());
    }
}
