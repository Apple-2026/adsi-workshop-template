package com.example.attendance.timerecord.dto;

import java.util.List;

public record SubordinatesTodayResponse(
        List<SubordinateToday> subordinates
) {

    public record SubordinateToday(
            Long id,
            String name,
            String department,
            String clockIn,
            String clockOut,
            String status
    ) {}
}
