package com.example.attendance.paidleave;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.request.LeaveType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PaidLeaveServiceTest {

    private PaidLeaveBalanceRepository repository;
    private PaidLeaveServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(PaidLeaveBalanceRepository.class);
        service = new PaidLeaveServiceImpl(repository);
    }

    @Test
    @DisplayName("getBalance: 既存の残日数を正しく返す")
    void getBalance_existingEmployee_returnsBalance() {
        var balance = PaidLeaveBalance.builder()
                .employeeId(1L)
                .fiscalYear(2026)
                .grantedDays(20)
                .usedDays(3.5)
                .build();
        when(repository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(Optional.of(balance));

        PaidLeaveBalance result = service.getBalance(1L, 2026);

        assertThat(result.getRemainingDays()).isEqualTo(16.5);
    }

    @Test
    @DisplayName("getBalance: 残高がない場合は例外")
    void getBalance_noBalance_throwsException() {
        when(repository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getBalance(1L, 2026))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("consume: FULL_DAY で usedDays が 1 加算される")
    void consume_fullDay_decrementsByOne() {
        var balance = PaidLeaveBalance.builder()
                .employeeId(1L)
                .fiscalYear(2026)
                .grantedDays(20)
                .usedDays(3.0)
                .build();
        when(repository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(Optional.of(balance));

        service.consume(1L, 2026, LeaveType.FULL_DAY);

        ArgumentCaptor<PaidLeaveBalance> captor = ArgumentCaptor.forClass(PaidLeaveBalance.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getUsedDays()).isEqualTo(4.0);
    }

    @Test
    @DisplayName("consume: AM_HALF で usedDays が 0.5 加算される")
    void consume_halfDay_decrementsByHalf() {
        var balance = PaidLeaveBalance.builder()
                .employeeId(1L)
                .fiscalYear(2026)
                .grantedDays(20)
                .usedDays(3.0)
                .build();
        when(repository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(Optional.of(balance));

        service.consume(1L, 2026, LeaveType.AM_HALF);

        ArgumentCaptor<PaidLeaveBalance> captor = ArgumentCaptor.forClass(PaidLeaveBalance.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getUsedDays()).isEqualTo(3.5);
    }

    @Test
    @DisplayName("consume: 残日数不足で例外")
    void consume_insufficientBalance_throwsException() {
        var balance = PaidLeaveBalance.builder()
                .employeeId(1L)
                .fiscalYear(2026)
                .grantedDays(20)
                .usedDays(20.0)
                .build();
        when(repository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(Optional.of(balance));

        assertThatThrownBy(() -> service.consume(1L, 2026, LeaveType.FULL_DAY))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("restore: usedDays が戻される")
    void restore_addsBackDays() {
        var balance = PaidLeaveBalance.builder()
                .employeeId(1L)
                .fiscalYear(2026)
                .grantedDays(20)
                .usedDays(5.0)
                .build();
        when(repository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(Optional.of(balance));

        service.restore(1L, 2026, LeaveType.FULL_DAY);

        ArgumentCaptor<PaidLeaveBalance> captor = ArgumentCaptor.forClass(PaidLeaveBalance.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getUsedDays()).isEqualTo(4.0);
    }

    @Test
    @DisplayName("hasEnoughBalance: 残日数が十分ならtrue、不足ならfalse")
    void hasEnoughBalance_sufficient_returnsTrue() {
        var balance = PaidLeaveBalance.builder()
                .employeeId(1L)
                .fiscalYear(2026)
                .grantedDays(20)
                .usedDays(19.5)
                .build();
        when(repository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(Optional.of(balance));

        assertThat(service.hasEnoughBalance(1L, 2026, LeaveType.FULL_DAY)).isFalse();
        assertThat(service.hasEnoughBalance(1L, 2026, LeaveType.AM_HALF)).isTrue();
    }
}
