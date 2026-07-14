package com.example.attendance.request.dto;

import com.example.attendance.request.LeaveType;
import com.example.attendance.request.RequestType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateRequestBody(
        @NotNull RequestType type,
        @NotNull LocalDate targetDate,
        String correctedClockIn,
        String correctedClockOut,
        LeaveType leaveType,
        String reason,
        Long originalRequestId
) {}
