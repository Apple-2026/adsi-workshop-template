package com.example.attendance.common;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record WorkDuration(
        int workingMinutes,
        int overtimeMinutes,
        int lateNightMinutes
) {

    private static final int BREAK_MINUTES = 60;
    private static final LocalTime OVERTIME_START = LocalTime.of(18, 0);
    private static final LocalTime LATE_NIGHT_START = LocalTime.of(22, 0);

    public static WorkDuration calculate(LocalDateTime clockIn, LocalDateTime clockOut, boolean isHalfDay) {
        if (clockOut == null) {
            return new WorkDuration(0, 0, 0);
        }

        int totalMinutes = (int) Duration.between(clockIn, clockOut).toMinutes();
        int breakDeduction = isHalfDay ? 0 : BREAK_MINUTES;
        int working = Math.max(0, totalMinutes - breakDeduction);

        LocalTime outTime = clockOut.toLocalTime();

        int overtime = 0;
        if (outTime.isAfter(OVERTIME_START)) {
            overtime = (int) Duration.between(OVERTIME_START, outTime).toMinutes();
        }

        int lateNight = 0;
        if (outTime.isAfter(LATE_NIGHT_START)) {
            lateNight = (int) Duration.between(LATE_NIGHT_START, outTime).toMinutes();
        }

        return new WorkDuration(working, overtime, lateNight);
    }
}
