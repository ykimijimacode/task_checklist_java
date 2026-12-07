package com.example.task_checklist.memo.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Memo {

	private Long id;
	private Long taskId;
	private String body;
	private Integer position;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}