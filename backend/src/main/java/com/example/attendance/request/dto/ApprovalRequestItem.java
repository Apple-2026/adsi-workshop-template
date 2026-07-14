package com.example.attendance.request.dto;

import com.example.attendance.request.LeaveType;
import com.example.attendance.request.Request;
import com.example.attendance.request.RequestStatus;
import com.example.attendance.request.RequestType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ApprovalRequestItem(
        Long id,
        EmployeeSummary employee,
        RequestType type,
        RequestStatus status,
        LocalDate targetDate,
        String correctedClockIn,
        String correctedClockOut,
        LeaveType leaveType,
        String reason,
        LocalDateTime createdAt
) {
    public record EmployeeSummary(Long id, String name) {}

    public static ApprovalRequestItem from(Request request, String employeeName) {
        return new ApprovalRequestItem(
                request.getId(),
                new EmployeeSummary(request.getEmployeeId(), employeeName),
                request.getType(),
                request.getStatus(),
                request.getTargetDate(),
                request.getCorrectedClockIn(),
                request.getCorrectedClockOut(),
                request.getLeaveType(),
                request.getReason(),
                request.getCreatedAt()
        );
    }
}
