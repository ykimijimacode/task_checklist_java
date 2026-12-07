package com.example.task_checklist.dashboard.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.task_checklist.task.Task;

class DashboardMapperTest {

    private DashboardMapper dashboardMapper;

    private LocalDate today;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        dashboardMapper = new DashboardMapper();

        today = LocalDate.of(2026, 11, 26);
        now = LocalDateTime.of(2026, 11, 26, 10, 0);
    }

    private Task createTask(
            Long id,
            String title,
            LocalDate taskDate,
            LocalTime dueTime) {

        return Task.builder()
                .id(id)
                .title(title)
                .taskDate(taskDate)
                .dueTime(dueTime)
                .build();
    }

    @Test
    void タスクを渡した場合_表示用DTOに変換する() {
        Task task = createTask(
                1L,
                "テストタスク",
                today,
                LocalTime.of(11, 30)
        );

        List<DashboardTaskItem> result =
                dashboardMapper.toTaskItems(List.of(task), today, now);

        assertThat(result).hasSize(1);

        DashboardTaskItem item = result.get(0);

        assertThat(item.id()).isEqualTo("1");
        assertThat(item.title()).isEqualTo("テストタスク");
        assertThat(item.dueTime()).isEqualTo("11:30");
        assertThat(item.isOverdue()).isFalse();
        assertThat(item.daysOverdue()).isEqualTo("0日前");
    }

    @Test
    void 期限時刻が現在時刻より前の場合_期限超過になる() {
        Task task = createTask(
                1L,
                "期限超過タスク",
                today,
                LocalTime.of(9, 0)
        );

        List<DashboardTaskItem> result =
                dashboardMapper.toTaskItems(List.of(task), today, now);

        assertThat(result.get(0).isOverdue()).isTrue();
    }

    @Test
    void 期限時刻が現在時刻と同じ場合_期限超過にならない() {
        Task task = createTask(
                1L,
                "期限時刻と現在時刻が同じタスク",
                today,
                LocalTime.of(10, 0)
        );

        List<DashboardTaskItem> result =
                dashboardMapper.toTaskItems(List.of(task), today, now);

        assertThat(result.get(0).isOverdue()).isFalse();
    }

    @Test
    void 期限時刻が未設定の場合_dueTimeにnullを設定して期限超過にしない() {
        Task task = createTask(
                1L,
                "期限時刻なしタスク",
                today,
                null
        );

        List<DashboardTaskItem> result =
                dashboardMapper.toTaskItems(List.of(task), today, now);

        DashboardTaskItem item = result.get(0);

        assertThat(item.dueTime()).isNull();
        assertThat(item.isOverdue()).isFalse();
    }

    @Test
    void 期限を過ぎたタスクの場合_期限超過日数を表示用文字列に変換する() {
        Task task = createTask(
                1L,
                "期限超過タスク",
                today.minusDays(3),
                LocalTime.of(9, 0)
        );

        List<DashboardTaskItem> result =
                dashboardMapper.toTaskItems(List.of(task), today, now);

        assertThat(result.get(0).daysOverdue()).isEqualTo("3日前");
    }

    @Test
    void 複数のタスクを渡した場合_元の順序で変換する() {
        Task first = createTask(
                1L, "タスクA", today, LocalTime.of(9, 0));

        Task second = createTask(
                2L, "タスクB", today, LocalTime.of(10, 0));

        List<DashboardTaskItem> result =
                dashboardMapper.toTaskItems(List.of(first, second), today, now);

        assertThat(result)
                .extracting(DashboardTaskItem::title)
                .containsExactly("タスクA", "タスクB");
    }

    @Test
    void 空のタスクリストを渡した場合_空リストを返す() {
        List<DashboardTaskItem> result =
                dashboardMapper.toTaskItems(List.of(), today, now);

        assertThat(result).isEmpty();
    }
}