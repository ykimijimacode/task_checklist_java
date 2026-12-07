
package com.example.task_checklist.memo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.memo.dto.Memo;
import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;

@ExtendWith(MockitoExtension.class)
class MemoServiceTest {

    @Mock
    private MemoRepository memoRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private MemoService memoService;

    private static final Long TASK_ID = 1L;
    private static final Long USER_ID = 10L;

    private void stubTaskExists() {
        when(taskRepository.findByIdAndUserId(TASK_ID, USER_ID))
                .thenReturn(Optional.of(
                        Task.builder()
                                .id(TASK_ID)
                                .userId(USER_ID)
                                .build()));
    }

    @Test
    void positionが1から4の場合_メモを保存できる() {

        stubTaskExists();

        List<Memo> input = List.of(
                Memo.builder().position(1).body("メモ1").build(),
                Memo.builder().position(2).body("メモ2").build(),
                Memo.builder().position(3).body("メモ3").build(),
                Memo.builder().position(4).body("メモ4").build());

        when(memoRepository.findByTaskIdAndUserId(TASK_ID, USER_ID))
                .thenReturn(input);

        List<Memo> result = memoService.saveAll(TASK_ID, USER_ID, input);

        assertThat(result).hasSize(4);

        ArgumentCaptor<Memo> captor = ArgumentCaptor.forClass(Memo.class);

        verify(memoRepository).deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
        verify(memoRepository, times(4)).save(captor.capture(), eq(USER_ID));

        List<Memo> savedMemos = captor.getAllValues();

        for (int i = 0; i < 4; i++) {
            assertThat(savedMemos.get(i).getTaskId()).isEqualTo(TASK_ID);
            assertThat(savedMemos.get(i).getPosition()).isEqualTo(i + 1);
            assertThat(savedMemos.get(i).getBody()).isEqualTo("メモ" + (i + 1));
        }
    }

    @Test
    void positionが1未満の場合_保存できない() {

        stubTaskExists();

        List<Memo> input = List.of(
                Memo.builder().position(0).body("メモ").build());

        assertThatThrownBy(() -> memoService.saveAll(TASK_ID, USER_ID, input))
                .isInstanceOf(IllegalArgumentException.class);

        verify(memoRepository, never())
                .deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
        verify(memoRepository, never()).save(any(Memo.class), eq(USER_ID));
    }

    @Test
    void positionが4より大きい場合_保存できない() {

        stubTaskExists();

        List<Memo> input = List.of(
                Memo.builder().position(5).body("メモ").build());

        assertThatThrownBy(() -> memoService.saveAll(TASK_ID, USER_ID, input))
                .isInstanceOf(IllegalArgumentException.class);

        verify(memoRepository, never())
                .deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
    }

    @Test
    void positionがnullの場合_保存できない() {

        stubTaskExists();

        List<Memo> input = List.of(
                Memo.builder().position(null).body("メモ").build());

        assertThatThrownBy(() -> memoService.saveAll(TASK_ID, USER_ID, input))
                .isInstanceOf(IllegalArgumentException.class);

        verify(memoRepository, never())
                .deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
    }

    @Test
    void 同じタスク内でpositionが重複する場合_保存できない() {

        stubTaskExists();

        List<Memo> input = List.of(
                Memo.builder().position(1).body("メモ1").build(),
                Memo.builder().position(1).body("メモ2").build());

        assertThatThrownBy(() -> memoService.saveAll(TASK_ID, USER_ID, input))
                .isInstanceOf(IllegalArgumentException.class);

        verify(memoRepository, never())
                .deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
        verify(memoRepository, never()).save(any(Memo.class), eq(USER_ID));
    }

    @Test
    void メモが5件以上の場合_保存できない() {

        stubTaskExists();

        List<Memo> input = List.of(
                Memo.builder().position(1).body("メモ1").build(),
                Memo.builder().position(2).body("メモ2").build(),
                Memo.builder().position(3).body("メモ3").build(),
                Memo.builder().position(4).body("メモ4").build(),
                Memo.builder().position(1).body("メモ5").build());

        assertThatThrownBy(() -> memoService.saveAll(TASK_ID, USER_ID, input))
                .isInstanceOf(IllegalArgumentException.class);

        verify(memoRepository, never())
                .deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
    }

    @Test
    void メモ一覧がnullの場合_保存できない() {

        stubTaskExists();

        assertThatThrownBy(() -> memoService.saveAll(TASK_ID, USER_ID, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(memoRepository, never())
                .deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
    }

    @Test
    void タスクが存在しない場合_メモを保存できない() {

        when(taskRepository.findByIdAndUserId(TASK_ID, USER_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> memoService.saveAll(TASK_ID, USER_ID, List.of()))
                .isInstanceOf(ResponseStatusException.class);

        verify(memoRepository, never())
                .deleteAllByTaskIdAndUserId(TASK_ID, USER_ID);
    }

    @Test
    void タスクが存在しない場合_メモを取得できない() {

        when(taskRepository.findByIdAndUserId(TASK_ID, USER_ID))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> memoService.findByTaskId(TASK_ID, USER_ID))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.NOT_FOUND));

        verify(memoRepository, never())
                .findByTaskIdAndUserId(TASK_ID, USER_ID);
    }

    @Test
    void メモが存在しない場合_空のメモを1件返す() {

        stubTaskExists();

        when(memoRepository.findByTaskIdAndUserId(TASK_ID, USER_ID))
                .thenReturn(List.of());

        List<Memo> result = memoService.findByTaskId(TASK_ID, USER_ID);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isNotNull();
        assertThat(result.get(0).getTaskId()).isEqualTo(TASK_ID);
        assertThat(result.get(0).getPosition()).isEqualTo(1);
        assertThat(result.get(0).getBody()).isEmpty();
    }
}
