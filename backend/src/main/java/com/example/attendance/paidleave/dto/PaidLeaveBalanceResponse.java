package com.example.attendance.paidleave.dto;

import com.example.attendance.paidleave.PaidLeaveBalance;

public record PaidLeaveBalanceResponse(
        int fiscalYear,
        int grantedDays,
        double usedDays,
        double remainingDays
) {
    public static PaidLeaveBalanceResponse from(PaidLeaveBalance balance) {
        return new PaidLeaveBalanceResponse(
                balance.getFiscalYear(),
                balance.getGrantedDays(),
                balance.getUsedDays(),
                balance.getRemainingDays()
        );
    }
}
