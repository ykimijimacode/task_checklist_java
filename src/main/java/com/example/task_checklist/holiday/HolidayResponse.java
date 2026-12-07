package com.example.task_checklist.holiday;

import java.time.LocalDate;
import java.util.List;

public record HolidayResponse(LocalDate validFrom, LocalDate validTo, List<LocalDate> holidays) {
}