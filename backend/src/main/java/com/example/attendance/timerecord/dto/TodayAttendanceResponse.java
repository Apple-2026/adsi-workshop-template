package com.example.attendance.timerecord.dto;

import java.util.List;

public record TodayAttendanceResponse(
        List<TimeRecordResponse> records,
        boolean canClockIn,
        boolean canClockOut
) {}
