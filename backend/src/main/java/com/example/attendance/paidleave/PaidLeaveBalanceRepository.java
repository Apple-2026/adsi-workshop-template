package com.example.attendance.paidleave;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaidLeaveBalanceRepository extends JpaRepository<PaidLeaveBalance, Long> {

    Optional<PaidLeaveBalance> findByEmployeeIdAndFiscalYear(Long employeeId, int fiscalYear);
}
