package com.example.attendance.paidleave;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.request.LeaveType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaidLeaveServiceImpl implements PaidLeaveService {

    private final PaidLeaveBalanceRepository repository;

    public PaidLeaveServiceImpl(PaidLeaveBalanceRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public PaidLeaveBalance getBalance(Long employeeId, int fiscalYear) {
        return repository.findByEmployeeIdAndFiscalYear(employeeId, fiscalYear)
                .orElseThrow(() -> new BusinessException("BALANCE_NOT_FOUND", "有休残日数情報が見つかりません"));
    }

    @Override
    public void consume(Long employeeId, int fiscalYear, LeaveType leaveType) {
        PaidLeaveBalance balance = getBalance(employeeId, fiscalYear);
        double days = toDays(leaveType);

        if (balance.getRemainingDays() < days) {
            throw new BusinessException("INSUFFICIENT_BALANCE", "有休残日数が不足しています");
        }

        balance.setUsedDays(balance.getUsedDays() + days);
        repository.save(balance);
    }

    @Override
    public void restore(Long employeeId, int fiscalYear, LeaveType leaveType) {
        PaidLeaveBalance balance = getBalance(employeeId, fiscalYear);
        double days = toDays(leaveType);
        balance.setUsedDays(balance.getUsedDays() - days);
        repository.save(balance);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasEnoughBalance(Long employeeId, int fiscalYear, LeaveType leaveType) {
        PaidLeaveBalance balance = getBalance(employeeId, fiscalYear);
        return balance.getRemainingDays() >= toDays(leaveType);
    }

    private double toDays(LeaveType leaveType) {
        return leaveType == LeaveType.FULL_DAY ? 1.0 : 0.5;
    }
}
