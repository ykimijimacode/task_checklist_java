package com.example.task_checklist.memo;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.memo.dto.Memo;

@RestController
@RequestMapping("/api/v1/tasks/{taskId}")
public class MemoController {

	private final MemoService memoService;

	public MemoController(MemoService memoService) {
		this.memoService = memoService;
	}

	/**
	 * メモ一覧取得
	 */
	@GetMapping("/memo")
	public ResponseEntity<List<Memo>> index(@PathVariable Long taskId,
			@AuthenticationPrincipal CustomUserDetails userDetails) {

		List<Memo> memos = memoService.findByTaskId(taskId, userDetails.getId());

		return ResponseEntity.ok(memos);
	}

	/**
	 * メモ一括保存
	 */
	@PutMapping("/memos")
	public ResponseEntity<List<Memo>> update(@PathVariable Long taskId, @RequestBody MemoBulkRequest request,
			@AuthenticationPrincipal CustomUserDetails userDetails) {

		List<Memo> memos = memoService.saveAll(taskId, userDetails.getId(), request.memos());

		return ResponseEntity.ok(memos);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Void> handleIllegalArgumentException(IllegalArgumentException e) {

		return ResponseEntity.unprocessableContent().build();
	}
}