package com.example.task_checklist.schedule;

import java.util.Arrays;

public enum CycleType {

	DAILY(0, "daily"), WEEKDAYS(1, "weekdays"), WEEK_START(2, "week_start"), WEEK_END(3, "week_end"),
	WEEKLY(4, "weekly"), MONTHLY(5, "monthly"), YEARLY(6, "yearly");

	private final int value;
	private final String name;

	CycleType(int value, String name) {
		this.value = value;
		this.name = name;
	}

	public int getValue() {
		return value;
	}

	public String getName() {
		return name;
	}

	public static CycleType fromValue(int value) {
		return Arrays.stream(values()).filter(type -> type.value == value).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("不正なcycle_typeです: " + value));
	}

	public static CycleType fromName(String name) {
		return Arrays.stream(values()).filter(type -> type.name.equals(name)).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("不正なcycle_typeです: " + name));
	}
}