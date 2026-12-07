package com.example.task_checklist.attach;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

class AttachStorageServiceTest {

    @TempDir
    Path tempDir;

    private AttachStorageService attachStorageService;

    @BeforeEach
    void setUp() {
        attachStorageService =
                new AttachStorageService(tempDir.toString());
    }

    @Test
    void 正常なファイルの場合_ファイルを保存できる() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        String storedName = attachStorageService.save(file);

        assertThat(storedName).isNotNull();
        assertThat(tempDir.resolve(storedName)).exists();
        assertThat(tempDir.resolve(storedName))
                .hasContent("test content");
    }

    @Test
    void 同じファイルを複数回保存した場合_異なるファイル名が生成される() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        String firstName = attachStorageService.save(file);
        String secondName = attachStorageService.save(file);

        assertThat(firstName).isNotEqualTo(secondName);
        assertThat(tempDir.resolve(firstName)).exists();
        assertThat(tempDir.resolve(secondName)).exists();
    }

    @Test
    void 拡張子があるファイルの場合_元の拡張子を保持する() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "pdf content".getBytes()
        );

        String storedName = attachStorageService.save(file);

        assertThat(storedName).endsWith(".pdf");
    }

    @Test
    void 保存済みファイルの場合_ファイルを読み込める() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        String storedName = attachStorageService.save(file);

        Resource resource = attachStorageService.load(storedName);

        String content;
        try (var inputStream = resource.getInputStream()) {
            content = new String(inputStream.readAllBytes());
        }

        assertThat(resource.exists()).isTrue();
        assertThat(resource.isReadable()).isTrue();
        assertThat(content).isEqualTo("test content");
    }

    @Test
    void ファイルが存在しない場合_IOExceptionを送出する() {
        assertThatThrownBy(() -> attachStorageService.load("not-found.txt"))
                .isInstanceOf(IOException.class);
    }

    @Test
    void 保存ファイル名がnullの場合_IOExceptionを送出する() {
        assertThatThrownBy(() -> attachStorageService.load(null))
                .isInstanceOf(IOException.class);
    }

    @Test
    void 保存ファイル名が空の場合_IOExceptionを送出する() {
        assertThatThrownBy(() -> attachStorageService.load(" "))
                .isInstanceOf(IOException.class);
    }

    @Test
    void ディレクトリ外のファイルの場合_読み込めずIOExceptionを送出する() {
        assertThatThrownBy(() -> attachStorageService.load("../outside.txt"))
                .isInstanceOf(IOException.class);
    }

    @Test
    void 保存済みファイルの場合_ファイルを削除できる() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        String storedName = attachStorageService.save(file);
        Path savedPath = tempDir.resolve(storedName);

        assertThat(savedPath).exists();

        attachStorageService.delete(storedName);

        assertThat(savedPath).doesNotExist();
    }

    @Test
    void ファイルが存在しない場合_削除しても例外にならない() {
        assertThatCode(() -> attachStorageService.delete("not-found.txt"))
                .doesNotThrowAnyException();
    }

    @Test
    void 保存ファイル名がnullの場合_削除しても例外にならない() {
        assertThatCode(() -> attachStorageService.delete(null))
                .doesNotThrowAnyException();
    }

    @Test
    void ディレクトリ外のファイルの場合_削除できずIOExceptionを送出する() {
        assertThatThrownBy(() -> attachStorageService.delete("../outside.txt"))
                .isInstanceOf(IOException.class);
    }
}