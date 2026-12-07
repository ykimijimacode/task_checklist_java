package com.example.task_checklist.service.schedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class YearlyScheduleRule extends BaseScheduleRule {

    public YearlyScheduleRule(LocalDate startDate, LocalDate endDate) {

        super(startDate, endDate, null);
    }

    @Override
    public List<LocalDate> dates() {

        List<LocalDate> result = new ArrayList<>();

        int yearOffset = 0;
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            result.add(current);
            yearOffset++;
            current = startDate.plusYears(yearOffset);
        }

        return result;
    }
}