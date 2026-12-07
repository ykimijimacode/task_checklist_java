package com.example.task_checklist.attach;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import com.example.task_checklist.task.Task;
import com.example.task_checklist.task.TaskRepository;

@ExtendWith(MockitoExtension.class)
class AttachServiceTest {

    @Mock
    private AttachRepository attachRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private AttachStorageService attachStorageService;

    @InjectMocks
    private AttachService attachService;

    private final Long taskId = 1L;
    private final Long userId = 10L;

    private Task createTask() {
        return Task.builder()
                .id(taskId)
                .userId(userId)
                .title("テストタスク")
                .build();
    }

    private MockMultipartFile createFile() {
        return new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );
    }

    // 一覧取得

    @Test
    void タスクが存在する場合_紐づく添付ファイル一覧を取得できる() {
        Attach attach = Attach.builder()
                .id(1L)
                .taskId(taskId)
                .name("test.txt")
                .storedName("stored.txt")
                .build();

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.findByTaskIdAndUserId(taskId, userId))
                .thenReturn(List.of(attach));

        List<Attach> result = attachService.findByTaskId(taskId, userId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("test.txt");

        verify(attachRepository).findByTaskIdAndUserId(taskId, userId);
    }

    @Test
    void タスクが存在しない場合_例外を送出する() {
        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> attachService.findByTaskId(taskId, userId))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);

        verifyNoInteractions(attachRepository);
    }

    // 保存

    @Test
    void 正常なファイルの場合_添付ファイルを保存できる() throws IOException {
        MockMultipartFile file = createFile();

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.countByTaskIdAndUserId(taskId, userId))
                .thenReturn(0);
        when(attachStorageService.save(file)).thenReturn("stored-file.txt");
        when(attachRepository.save(any(Attach.class), eq(userId)))
                .thenReturn(100L);

        Attach result = attachService.save(taskId, userId, file);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getTaskId()).isEqualTo(taskId);
        assertThat(result.getName()).isEqualTo("test.txt");
        assertThat(result.getStoredName()).isEqualTo("stored-file.txt");

        verify(attachStorageService).save(file);
        verify(attachRepository).save(any(Attach.class), eq(userId));
    }

    @Test
    void ファイル名にパス部分が含まれる場合_パス部分を除去して保存する() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "C:\\fakepath\\test.txt",
                "text/plain",
                "test".getBytes()
        );

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.countByTaskIdAndUserId(taskId, userId))
                .thenReturn(0);
        when(attachStorageService.save(file)).thenReturn("stored.txt");
        when(attachRepository.save(any(Attach.class), eq(userId)))
                .thenReturn(1L);

        Attach result = attachService.save(taskId, userId, file);

        assertThat(result.getName()).isEqualTo("test.txt");
    }

    @Test
    void タスクが存在しない場合_保存せず例外を送出する() {
        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> attachService.save(taskId, userId, createFile()))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);

        verifyNoInteractions(attachRepository, attachStorageService);
    }

    @Test
    void ファイルがnullの場合_例外を送出する() {
        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));

        assertThatThrownBy(() -> attachService.save(taskId, userId, null))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(attachRepository, attachStorageService);
    }

    @Test
    void ファイルが空の場合_例外を送出する() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));

        assertThatThrownBy(() -> attachService.save(taskId, userId, file))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(attachStorageService);
    }

    @Test
    void ファイルサイズが10MBを超える場合_例外を送出する() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.txt",
                "text/plain",
                new byte[10 * 1024 * 1024 + 1]
        );

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));

        assertThatThrownBy(() -> attachService.save(taskId, userId, file))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(attachStorageService);
    }

    @Test
    void ファイルサイズがちょうど10MBの場合_保存できる() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "limit.txt",
                "text/plain",
                new byte[10 * 1024 * 1024]
        );

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.countByTaskIdAndUserId(taskId, userId))
                .thenReturn(0);
        when(attachStorageService.save(file)).thenReturn("stored.txt");
        when(attachRepository.save(any(Attach.class), eq(userId)))
                .thenReturn(1L);

        Attach result = attachService.save(taskId, userId, file);

        assertThat(result).isNotNull();
    }

    @Test
    void 添付ファイルがすでに5件ある場合_例外を送出する() {
        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.countByTaskIdAndUserId(taskId, userId))
                .thenReturn(5);

        assertThatThrownBy(() -> attachService.save(taskId, userId, createFile()))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(attachStorageService);
        verify(attachRepository, never()).save(any(), any());
    }

    @Test
    void ファイル名が不正な場合_例外を送出する() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                " ",
                "text/plain",
                "test".getBytes()
        );

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.countByTaskIdAndUserId(taskId, userId))
                .thenReturn(0);

        assertThatThrownBy(() -> attachService.save(taskId, userId, file))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(attachStorageService);
    }

    @Test
    void DB登録に失敗した場合_保存済みファイルを削除する() throws IOException {
        MockMultipartFile file = createFile();

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.countByTaskIdAndUserId(taskId, userId))
                .thenReturn(0);
        when(attachStorageService.save(file)).thenReturn("stored.txt");
        when(attachRepository.save(any(Attach.class), eq(userId)))
                .thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> attachService.save(taskId, userId, file))
                .isInstanceOf(RuntimeException.class);

        verify(attachStorageService).delete("stored.txt");
    }

    @Test
    void ファイル保存時にIOExceptionが発生した場合_例外を送出する() throws IOException {
        MockMultipartFile file = createFile();

        when(taskRepository.findByIdAndUserId(taskId, userId))
                .thenReturn(Optional.of(createTask()));
        when(attachRepository.countByTaskIdAndUserId(taskId, userId))
                .thenReturn(0);
        when(attachStorageService.save(file))
                .thenThrow(new IOException("storage error"));

        assertThatThrownBy(() -> attachService.save(taskId, userId, file))
                .isInstanceOf(RuntimeException.class);

        verify(attachRepository, never()).save(any(), any());
        verify(attachStorageService, never()).delete(anyString());
    }

    // 削除

    @Test
    void 添付ファイルが存在する場合_正常に削除できる() throws IOException {
        Attach attach = Attach.builder()
                .id(1L)
                .taskId(taskId)
                .storedName("stored.txt")
                .build();

        when(attachRepository.findByIdAndTaskIdAndUserId(1L, taskId, userId))
                .thenReturn(Optional.of(attach));
        when(attachRepository.deleteByIdAndTaskIdAndUserId(1L, taskId, userId))
                .thenReturn(1);

        boolean result = attachService.delete(1L, taskId, userId);

        assertThat(result).isTrue();

        verify(attachStorageService).delete("stored.txt");
        verify(attachRepository).deleteByIdAndTaskIdAndUserId(1L, taskId, userId);
    }

    @Test
    void 添付ファイルが存在しない場合_falseを返す() {
        when(attachRepository.findByIdAndTaskIdAndUserId(1L, taskId, userId))
                .thenReturn(Optional.empty());

        boolean result = attachService.delete(1L, taskId, userId);

        assertThat(result).isFalse();

        verifyNoInteractions(attachStorageService);
        verify(attachRepository, never())
                .deleteByIdAndTaskIdAndUserId(any(), any(), any());
    }

    @Test
    void ファイル削除に失敗した場合_例外を送出してDB登録を削除しない() throws IOException {
        Attach attach = Attach.builder()
                .id(1L)
                .taskId(taskId)
                .storedName("stored.txt")
                .build();

        when(attachRepository.findByIdAndTaskIdAndUserId(1L, taskId, userId))
                .thenReturn(Optional.of(attach));
        doThrow(new IOException("storage error"))
                .when(attachStorageService).delete("stored.txt");

        assertThatThrownBy(() -> attachService.delete(1L, taskId, userId))
                .isInstanceOf(IllegalStateException.class);

        verify(attachRepository, never())
                .deleteByIdAndTaskIdAndUserId(any(), any(), any());
    }

    // ダウンロード

    @Test
    void 添付ファイルが存在する場合_ダウンロード対象を取得できる() throws IOException {
        Attach attach = Attach.builder()
                .id(1L)
                .taskId(taskId)
                .storedName("stored.txt")
                .build();

        Resource resource = mock(Resource.class);

        when(attachRepository.findByIdAndTaskIdAndUserId(1L, taskId, userId))
                .thenReturn(Optional.of(attach));
        when(attachStorageService.load("stored.txt")).thenReturn(resource);

        AttachDownload result = attachService.getDownload(1L, taskId, userId);

        assertThat(result).isNotNull();

        verify(attachStorageService).load("stored.txt");
    }

    @Test
    void 添付ファイルが存在しない場合_例外を送出する() {
        when(attachRepository.findByIdAndTaskIdAndUserId(1L, taskId, userId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> attachService.getDownload(1L, taskId, userId))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(attachStorageService);
    }

    @Test
    void ファイル読み込みに失敗した場合_例外を送出する() throws IOException {
        Attach attach = Attach.builder()
                .id(1L)
                .taskId(taskId)
                .storedName("stored.txt")
                .build();

        when(attachRepository.findByIdAndTaskIdAndUserId(1L, taskId, userId))
                .thenReturn(Optional.of(attach));
        when(attachStorageService.load("stored.txt"))
                .thenThrow(new IOException("storage error"));

        assertThatThrownBy(() -> attachService.getDownload(1L, taskId, userId))
                .isInstanceOf(IllegalStateException.class);
    }
}