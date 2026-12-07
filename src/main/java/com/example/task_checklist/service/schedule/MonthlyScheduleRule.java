package com.example.task_checklist.service.schedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MonthlyScheduleRule extends BaseScheduleRule {

    public MonthlyScheduleRule(LocalDate startDate, LocalDate endDate) {

        super(startDate, endDate, null);
    }

    @Override
    public List<LocalDate> dates() {

        List<LocalDate> result = new ArrayList<>();

        int monthOffset = 0;
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            result.add(current);

            monthOffset++;
            current = startDate.plusMonths(monthOffset);
        }

        return result;
    }
}