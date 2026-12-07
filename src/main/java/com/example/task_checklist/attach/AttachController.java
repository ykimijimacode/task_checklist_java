package com.example.task_checklist.attach;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.task_checklist.auth.CustomUserDetails;

import org.springframework.web.bind.annotation.RequestPart;

@RestController
@RequestMapping("/api/v1/tasks/{taskId}/attaches")
public class AttachController {

    private final AttachService attachService;

    public AttachController(AttachService attachService) {
        this.attachService = attachService;
    }

    /**
     * 添付ファイル一覧取得
     */
    @GetMapping
    public ResponseEntity<List<AttachResponse>> index(@PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        List<AttachResponse> attaches = attachService.findByTaskId(taskId, userDetails.getId()).stream()
                .map(this::toResponse).toList();

        return ResponseEntity.ok(attaches);
    }

    /**
     * 添付ファイルアップロード
     */
    @PostMapping
    public ResponseEntity<AttachResponse> upload(@PathVariable Long taskId, @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        try {
            Attach attach = attachService.save(taskId, userDetails.getId(), file);

            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(attach));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.unprocessableContent().build();
        }
    }

    /**
     * 添付ファイル削除
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> destroy(@PathVariable Long taskId, @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        boolean deleted = attachService.delete(id, taskId, userDetails.getId());

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    /**
     * 添付ファイルダウンロード
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<org.springframework.core.io.Resource> download(@PathVariable Long taskId,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails) {

        try {
            AttachDownload download = attachService.getDownload(id, taskId, userDetails.getId());

            return ResponseEntity.ok().contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                            org.springframework.http.ContentDisposition.attachment()
                                    .filename(download.attach().getName(), java.nio.charset.StandardCharsets.UTF_8)
                                    .build().toString())
                    .body(download.resource());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();

        } catch (IllegalStateException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private AttachResponse toResponse(Attach attach) {

        return new AttachResponse(attach.getId(), attach.getName(),
                "/api/v1/tasks/" + attach.getTaskId() + "/attaches/" + attach.getId() + "/download");
    }
}
