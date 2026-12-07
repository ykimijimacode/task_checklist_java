package com.example.task_checklist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TaskChecklistApplication {

	public static void main(String[] args) {
		SpringApplication.run(TaskChecklistApplication.class, args);
	}

}
