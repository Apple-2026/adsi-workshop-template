package com.example.attendance.timerecord;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.department.Department;
import com.example.attendance.department.DepartmentRepository;
import com.example.attendance.department.EmployeeDepartment;
import com.example.attendance.department.EmployeeDepartmentRepository;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import com.example.attendance.employee.Role;
import com.example.attendance.timerecord.dto.ClockRequest;
import com.example.attendance.timerecord.dto.TimeRecordResponse;
import com.example.attendance.timerecord.dto.TodayAttendanceResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private TimeRecordRepository timeRecordRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private EmployeeDepartmentRepository employeeDepartmentRepository;
    @Mock
    private DepartmentRepository departmentRepository;

    private AttendanceServiceImpl attendanceService;

    @BeforeEach
    void setUp() {
        attendanceService = new AttendanceServiceImpl(
                timeRecordRepository, employeeRepository,
                employeeDepartmentRepository, departmentRepository);
    }

    @Test
    @DisplayName("出勤打刻: 正常に出勤レコードが作成される")
    void clockIn_normal_createsRecord() {
        var request = new ClockRequest("出勤します");
        when(timeRecordRepository.findFirstByEmployeeIdAndRecordDateAndClockOutIsNullOrderByClockInDesc(
                any(), any())).thenReturn(Optional.empty());
        when(timeRecordRepository.save(any(TimeRecord.class))).thenAnswer(inv -> {
            TimeRecord r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        TimeRecordResponse result = attendanceService.clockIn(1L, request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.comment()).isEqualTo("出勤します");
    }

    @Test
    @DisplayName("退勤打刻: 出勤済みの場合に正常に退勤時刻が記録される")
    void clockOut_afterClockIn_recordsClockOut() {
        var request = new ClockRequest("退勤します");
        var existing = TimeRecord.builder()
                .id(1L)
                .employeeId(1L)
                .recordDate(LocalDate.now())
                .clockIn(LocalDateTime.now().minusHours(8))
                .build();
        when(timeRecordRepository.findFirstByEmployeeIdAndRecordDateAndClockOutIsNullOrderByClockInDesc(
                any(), any())).thenReturn(Optional.of(existing));
        when(timeRecordRepository.save(any(TimeRecord.class))).thenReturn(existing);

        TimeRecordResponse result = attendanceService.clockOut(1L, request);

        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("退勤打刻: 未出勤状態で退勤するとBusinessExceptionが投げられる")
    void clockOut_notClockedIn_throwsException() {
        var request = new ClockRequest(null);
        when(timeRecordRepository.findFirstByEmployeeIdAndRecordDateAndClockOutIsNullOrderByClockInDesc(
                any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attendanceService.clockOut(1L, request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("本日の打刻一覧: canClockIn/canClockOutが正しく判定される")
    void getToday_withOpenRecord_canClockOutTrue() {
        var openRecord = TimeRecord.builder()
                .id(1L)
                .employeeId(1L)
                .recordDate(LocalDate.now())
                .clockIn(LocalDateTime.now().minusHours(2))
                .build();
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockInAsc(any(), any()))
                .thenReturn(List.of(openRecord));

        TodayAttendanceResponse result = attendanceService.getToday(1L);

        assertThat(result.canClockIn()).isFalse();
        assertThat(result.canClockOut()).isTrue();
        assertThat(result.records()).hasSize(1);
    }

    @Test
    @DisplayName("本日の打刻一覧: 全レコード退勤済みならcanClockInがtrue")
    void getToday_allClockedOut_canClockInTrue() {
        var closedRecord = TimeRecord.builder()
                .id(1L)
                .employeeId(1L)
                .recordDate(LocalDate.now())
                .clockIn(LocalDateTime.now().minusHours(8))
                .clockOut(LocalDateTime.now())
                .build();
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockInAsc(any(), any()))
                .thenReturn(List.of(closedRecord));

        TodayAttendanceResponse result = attendanceService.getToday(1L);

        assertThat(result.canClockIn()).isTrue();
        assertThat(result.canClockOut()).isFalse();
    }

    @Test
    @DisplayName("出勤打刻: 未退勤レコードがある場合はBusinessException")
    void clockIn_withOpenRecord_throwsException() {
        var request = new ClockRequest(null);
        var openRecord = TimeRecord.builder()
                .id(1L)
                .employeeId(1L)
                .recordDate(LocalDate.now())
                .clockIn(LocalDateTime.now().minusHours(2))
                .build();
        when(timeRecordRepository.findFirstByEmployeeIdAndRecordDateAndClockOutIsNullOrderByClockInDesc(
                any(), any())).thenReturn(Optional.of(openRecord));

        assertThatThrownBy(() -> attendanceService.clockIn(1L, request))
                .isInstanceOf(BusinessException.class);
    }
}
