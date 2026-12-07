package com.example.task_checklist.attach;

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
public class Attach {

	private Long id;
	private Long taskId;
	private String name;
	private String storedName;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}