package com.example.task_checklist.attach;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MvcResult;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.support.AbstractControllerIntegrationTest;
import com.example.task_checklist.user.User;

class AttachControllerTest extends AbstractControllerIntegrationTest {

    @TempDir
    static Path uploadDir;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("app.upload.dir", () -> uploadDir.toString());
    }

    @Autowired
    private AttachRepository attachRepository;

    @Autowired
    private AttachStorageService attachStorageService;

    private Long userId;
    private Long taskId;
    private CustomUserDetails loginUser;

    @BeforeEach
    void setUp() {
        User user = testDataHelper.createUser("Attach Test");

        userId = user.getId();
        loginUser = testDataHelper.getLoginUser(user.getEmail());

        taskId = testDataHelper.createTask(userId, "Test Task");
    }

    @Test
    void 添付ファイルが存在する場合_一覧を取得できる() throws Exception {
        Attach attach = createAttach("test.txt", "hello");

        mockMvc.perform(get("/api/v1/tasks/{taskId}/attaches", taskId)
                .with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(attach.getId()))
                .andExpect(jsonPath("$[0].fileName").value("test.txt"))
                .andExpect(jsonPath("$[0].url").isNotEmpty());
    }

    @Test
    void 正常なファイルの場合_アップロードできる() throws Exception {
        byte[] content = "test file".getBytes();

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", content);

        mockMvc.perform(multipart("/api/v1/tasks/{taskId}/attaches", taskId)
                .file(file)
                .with(user(loginUser))
                .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("test.txt"))
                .andExpect(jsonPath("$.url").isNotEmpty());

        assertThat(attachRepository.countByTaskIdAndUserId(taskId, userId)).isEqualTo(1);

        Attach attach = attachRepository.findByTaskIdAndUserId(taskId, userId).get(0);

        assertThat(uploadDir.resolve(attach.getStoredName())).exists();
    }

    @Test
    void 自分の添付ファイルの場合_削除できる() throws Exception {
        Attach attach = createAttach("test.txt", "hello");

        Path filePath = uploadDir.resolve(attach.getStoredName());

        assertThat(filePath).exists();

        mockMvc.perform(delete("/api/v1/tasks/{taskId}/attaches/{id}", taskId, attach.getId())
                .with(user(loginUser))
                .with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(attachRepository.findByIdAndTaskIdAndUserId(
                attach.getId(), taskId, userId)).isEmpty();

        assertThat(filePath).doesNotExist();
    }

    @Test
    void 自分の添付ファイルの場合_ダウンロードできる() throws Exception {
        byte[] content = "a".repeat(1024 * 1024).getBytes();

        Attach attach = createAttach("test.txt", content);

        MvcResult result = mockMvc.perform(
                get("/api/v1/tasks/{taskId}/attaches/{id}/download", taskId, attach.getId())
                        .with(user(loginUser)))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        org.hamcrest.Matchers.containsString("attachment")))
                .andReturn();

        assertThat(result.getResponse().getContentAsByteArray()).isEqualTo(content);
    }

    @Test
    void 他ユーザーのタスクの場合_添付一覧を取得できない() throws Exception {
        OtherUserTask other = createOtherUserTask();

        mockMvc.perform(get("/api/v1/tasks/{taskId}/attaches", other.taskId())
                .with(user(loginUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 他ユーザーのタスクの場合_添付ファイルを登録できない() throws Exception {
        OtherUserTask other = createOtherUserTask();

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "test file".getBytes());

        mockMvc.perform(multipart("/api/v1/tasks/{taskId}/attaches", other.taskId())
                .file(file)
                .with(user(loginUser))
                .with(csrf()))
                .andExpect(status().isNotFound());

        assertThat(attachRepository.findByTaskIdAndUserId(
                other.taskId(), other.userId())).isEmpty();
    }

    @Test
    void 他ユーザーの添付ファイルの場合_削除できない() throws Exception {
        OtherUserTask other = createOtherUserTask();

        Attach attach = createAttach(
                other.taskId(), other.userId(), "other.txt", "other file".getBytes());

        Path filePath = uploadDir.resolve(attach.getStoredName());

        assertThat(filePath).exists();

        mockMvc.perform(delete(
                "/api/v1/tasks/{taskId}/attaches/{id}", other.taskId(), attach.getId())
                .with(user(loginUser))
                .with(csrf()))
                .andExpect(status().isNotFound());

        // DBレコードと実ファイルの両方が残っていること
        assertThat(attachRepository.findByIdAndTaskIdAndUserId(
                attach.getId(), other.taskId(), other.userId())).isPresent();

        assertThat(filePath).exists();
    }

    @Test
    void 他ユーザーの添付ファイルの場合_ダウンロードできない() throws Exception {
        OtherUserTask other = createOtherUserTask();

        Attach attach = createAttach(
                other.taskId(), other.userId(), "other.txt", "other file".getBytes());

        mockMvc.perform(get(
                "/api/v1/tasks/{taskId}/attaches/{id}/download", other.taskId(), attach.getId())
                .with(user(loginUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 未認証の場合_401を返す() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/{taskId}/attaches", taskId))
                .andExpect(status().isUnauthorized());
    }

    private Attach createAttach(String filename, String content) throws Exception {
        return createAttach(filename, content.getBytes());
    }

    private Attach createAttach(String filename, byte[] content) throws Exception {
        return createAttach(taskId, userId, filename, content);
    }

    private Attach createAttach(
            Long targetTaskId, Long targetUserId, String filename, byte[] content) throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file", filename, "text/plain", content);

        String storedName = attachStorageService.save(file);

        Attach attach = Attach.builder()
                .taskId(targetTaskId)
                .name(filename)
                .storedName(storedName)
                .build();

        attach.setId(attachRepository.save(attach, targetUserId));

        return attach;
    }

    private record OtherUserTask(Long userId, Long taskId) {
    }

    private OtherUserTask createOtherUserTask() {
        User otherUser = testDataHelper.createUser("Other User");
        Long otherTaskId = testDataHelper.createTask(otherUser.getId(), "Other Task");

        return new OtherUserTask(otherUser.getId(), otherTaskId);
    }
}