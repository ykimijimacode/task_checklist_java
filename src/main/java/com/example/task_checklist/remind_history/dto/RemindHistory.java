package com.example.task_checklist.remind_history.dto;

import java.time.LocalDateTime;
import java.util.List;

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
public class RemindHistory {

	public static final int PER_PAGE = 10;

	private Long id;
	private Long userId;
	private LocalDateTime sentAt;
	private String subject;
	private String body;
	private List<Long> taskIds;
}