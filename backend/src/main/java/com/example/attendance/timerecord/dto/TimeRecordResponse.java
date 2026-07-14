package com.example.attendance.timerecord.dto;

import com.example.attendance.timerecord.TimeRecord;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TimeRecordResponse(
        Long id,
        LocalDate date,
        LocalDateTime clockIn,
        LocalDateTime clockOut,
        String comment
) {
    public static TimeRecordResponse from(TimeRecord record) {
        return new TimeRecordResponse(
                record.getId(),
                record.getRecordDate(),
                record.getClockIn(),
                record.getClockOut(),
                record.getComment()
        );
    }
}
