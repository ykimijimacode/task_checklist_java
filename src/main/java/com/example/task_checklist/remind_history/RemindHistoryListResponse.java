package com.example.task_checklist.remind_history;

import java.util.List;

import com.example.task_checklist.remind_history.dto.RemindHistory;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RemindHistoryListResponse {

	private List<RemindHistory> remindHistories;
	private Meta meta;

	@Getter
	@Builder
	public static class Meta {
		private int from;
		private int to;
		private int currentPage;
		private int totalPages;
		private int totalCount;
	}
}