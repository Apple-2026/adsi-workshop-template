package com.example.attendance.paidleave;

import com.example.attendance.request.LeaveType;

public interface PaidLeaveService {

    PaidLeaveBalance getBalance(Long employeeId, int fiscalYear);

    void consume(Long employeeId, int fiscalYear, LeaveType leaveType);

    void restore(Long employeeId, int fiscalYear, LeaveType leaveType);

    boolean hasEnoughBalance(Long employeeId, int fiscalYear, LeaveType leaveType);
}
