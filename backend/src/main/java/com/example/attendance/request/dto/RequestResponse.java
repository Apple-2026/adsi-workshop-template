package com.example.attendance.request.dto;

import com.example.attendance.request.LeaveType;
import com.example.attendance.request.Request;
import com.example.attendance.request.RequestStatus;
import com.example.attendance.request.RequestType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RequestResponse(
        Long id,
        RequestType type,
        RequestStatus status,
        LocalDate targetDate,
        String correctedClockIn,
        String correctedClockOut,
        LeaveType leaveType,
        String reason,
        Long originalRequestId,
        LocalDateTime createdAt
) {
    public static RequestResponse from(Request request) {
        return new RequestResponse(
                request.getId(),
                request.getType(),
                request.getStatus(),
                request.getTargetDate(),
                request.getCorrectedClockIn(),
                request.getCorrectedClockOut(),
                request.getLeaveType(),
                request.getReason(),
                request.getOriginalRequestId(),
                request.getCreatedAt()
        );
    }
}
