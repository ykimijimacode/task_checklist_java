package com.example.task_checklist.attach;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.task.TaskRepository;

@Service
public class AttachService {

    private static final int MAX_FILES_PER_TASK = 5;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final AttachRepository attachRepository;
    private final TaskRepository taskRepository;
    private final AttachStorageService attachStorageService;

    public AttachService(AttachRepository attachRepository, TaskRepository taskRepository,
            AttachStorageService attachStorageService) {

        this.attachRepository = attachRepository;
        this.taskRepository = taskRepository;
        this.attachStorageService = attachStorageService;
    }

    /**
     * 添付ファイル一覧を取得する
     */
    @Transactional(readOnly = true)
    public List<Attach> findByTaskId(Long taskId, Long userId) {

        if (taskRepository.findByIdAndUserId(taskId, userId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "タスクが見つかりません。");
        }

        return attachRepository.findByTaskIdAndUserId(taskId, userId);
    }

    /**
     * 添付ファイルを保存する
     */
    @Transactional
    public Attach save(Long taskId, Long userId, MultipartFile file) {

        if (taskRepository.findByIdAndUserId(taskId, userId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "タスクが見つかりません。");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("ファイルが指定されていません。");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("ファイルサイズは10MB以内にしてください。");
        }

        if (attachRepository.countByTaskIdAndUserId(taskId, userId) >= MAX_FILES_PER_TASK) {
            throw new IllegalArgumentException("添付ファイルは最大5件までです。");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("ファイル名が指定されていません。");
        }

        // パス情報を除いたファイル名をDBに保存する
        originalFilename = originalFilename.replace("\\", "/");
        originalFilename = originalFilename.substring(originalFilename.lastIndexOf("/") + 1);

        if (originalFilename.isBlank() || originalFilename.length() > 255) {
            throw new IllegalArgumentException("ファイル名が不正です。");
        }

        String storedName = null;

        try {
            // 先にファイル本体を保存
            storedName = attachStorageService.save(file);

            Attach attach = Attach.builder().taskId(taskId).name(originalFilename).storedName(storedName).build();

            Long id = attachRepository.save(attach, userId);
            attach.setId(id);

            return attach;

        } catch (IOException | RuntimeException e) {

            // DB登録に失敗した場合はファイル本体も削除する
            if (storedName != null) {
                try {
                    attachStorageService.delete(storedName);
                } catch (IOException deleteException) {
                    e.addSuppressed(deleteException);
                }
            }

            throw new RuntimeException("添付ファイルの保存に失敗しました。", e);
        }
    }

    /**
     * 添付ファイルを削除する
     */
    @Transactional
    public boolean delete(Long id, Long taskId, Long userId) {

        Attach attach = attachRepository.findByIdAndTaskIdAndUserId(id, taskId, userId).orElse(null);

        if (attach == null) {
            return false;
        }

        // 先に実ファイルを削除
        try {
            attachStorageService.delete(attach.getStoredName());
        } catch (IOException e) {
            throw new IllegalStateException("添付ファイルの削除に失敗しました。", e);
        }

        // その後DBレコードを削除
        int deletedCount = attachRepository.deleteByIdAndTaskIdAndUserId(id, taskId, userId);

        return deletedCount > 0;
    }

    /**
     * ダウンロード対象のファイルを取得する
     */
    @Transactional(readOnly = true)
    public AttachDownload getDownload(Long id, Long taskId, Long userId) {

        Attach attach = attachRepository.findByIdAndTaskIdAndUserId(id, taskId, userId)
                .orElseThrow(() -> new IllegalArgumentException("添付ファイルが見つかりません。"));

        try {
            return new AttachDownload(attach, attachStorageService.load(attach.getStoredName()));
        } catch (IOException e) {
            throw new IllegalStateException("添付ファイルを読み込めません。", e);
        }
    }
}