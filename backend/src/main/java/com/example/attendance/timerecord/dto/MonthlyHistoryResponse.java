package com.example.attendance.timerecord.dto;

import java.util.List;

public record MonthlyHistoryResponse(
        String yearMonth,
        List<DailyRecord> records,
        MonthlySummaryBrief summary
) {

    public record DailyRecord(
            String date,
            String clockIn,
            String clockOut,
            Integer workingMinutes,
            Integer overtimeMinutes,
            String status
    ) {}

    public record MonthlySummaryBrief(
            int workingDays,
            int totalWorkingMinutes,
            int overtimeMinutes,
            int absentDays
    ) {}
}
