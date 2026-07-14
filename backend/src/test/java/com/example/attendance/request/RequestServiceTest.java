package com.example.attendance.request;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.department.Department;
import com.example.attendance.department.DepartmentRepository;
import com.example.attendance.department.EmployeeDepartment;
import com.example.attendance.department.EmployeeDepartmentRepository;
import com.example.attendance.paidleave.PaidLeaveService;
import com.example.attendance.request.dto.CreateRequestBody;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RequestServiceTest {

    private RequestRepository requestRepository;
    private PaidLeaveService paidLeaveService;
    private EmployeeDepartmentRepository employeeDepartmentRepository;
    private DepartmentRepository departmentRepository;
    private RequestServiceImpl service;

    @BeforeEach
    void setUp() {
        requestRepository = mock(RequestRepository.class);
        paidLeaveService = mock(PaidLeaveService.class);
        employeeDepartmentRepository = mock(EmployeeDepartmentRepository.class);
        departmentRepository = mock(DepartmentRepository.class);
        service = new RequestServiceImpl(requestRepository, paidLeaveService,
                employeeDepartmentRepository, departmentRepository);
    }

    private void setupApprover(Long employeeId) {
        var ed = EmployeeDepartment.builder().employeeId(employeeId).departmentId(1L).isPrimary(true).build();
        when(employeeDepartmentRepository.findByEmployeeIdAndIsPrimaryTrue(employeeId))
                .thenReturn(Optional.of(ed));
        var dept = Department.builder().id(1L).name("開発部").managerId(99L).build();
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(dept));
    }

    @Test
    @DisplayName("勤怠修正: 正常に作成される")
    void createAttendanceCorrection_valid_createsRequest() {
        setupApprover(1L);
        var body = new CreateRequestBody(
                RequestType.ATTENDANCE_CORRECTION,
                LocalDate.of(2026, 7, 10),
                "09:00", "18:00", null, "打刻忘れ", null);

        when(requestRepository.save(any(Request.class))).thenAnswer(inv -> {
            Request r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        Request result = service.createRequest(1L, body);

        assertThat(result.getType()).isEqualTo(RequestType.ATTENDANCE_CORRECTION);
        assertThat(result.getReason()).isEqualTo("打刻忘れ");
        assertThat(result.getApproverId()).isEqualTo(99L);
    }

    @Test
    @DisplayName("勤怠修正: 理由なしでエラー")
    void createAttendanceCorrection_noReason_throwsValidation() {
        var body = new CreateRequestBody(
                RequestType.ATTENDANCE_CORRECTION,
                LocalDate.of(2026, 7, 10),
                "09:00", "18:00", null, null, null);

        assertThatThrownBy(() -> service.createRequest(1L, body))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("理由");
    }

    @Test
    @DisplayName("休暇申請: 正常に作成される")
    void createLeaveRequest_valid_createsRequest() {
        setupApprover(1L);
        when(paidLeaveService.hasEnoughBalance(1L, 2026, LeaveType.FULL_DAY)).thenReturn(true);
        when(requestRepository.save(any(Request.class))).thenAnswer(inv -> {
            Request r = inv.getArgument(0);
            r.setId(2L);
            return r;
        });

        var body = new CreateRequestBody(
                RequestType.LEAVE,
                LocalDate.of(2026, 7, 15),
                null, null, LeaveType.FULL_DAY, "夏季休暇", null);

        Request result = service.createRequest(1L, body);

        assertThat(result.getType()).isEqualTo(RequestType.LEAVE);
        assertThat(result.getLeaveType()).isEqualTo(LeaveType.FULL_DAY);
    }

    @Test
    @DisplayName("休暇申請: 残日数不足でエラー")
    void createLeaveRequest_insufficientBalance_throwsException() {
        when(paidLeaveService.hasEnoughBalance(1L, 2026, LeaveType.FULL_DAY)).thenReturn(false);

        var body = new CreateRequestBody(
                RequestType.LEAVE,
                LocalDate.of(2026, 7, 15),
                null, null, LeaveType.FULL_DAY, null, null);

        assertThatThrownBy(() -> service.createRequest(1L, body))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("有休残日数");
    }

    @Test
    @DisplayName("休暇修正: 元申請がAPPROVEDなら作成可能")
    void createLeaveModification_originalApproved_createsRequest() {
        setupApprover(1L);
        var originalRequest = Request.builder()
                .id(5L).employeeId(1L).type(RequestType.LEAVE)
                .status(RequestStatus.APPROVED).leaveType(LeaveType.FULL_DAY)
                .targetDate(LocalDate.of(2026, 7, 10)).build();
        when(requestRepository.findById(5L)).thenReturn(Optional.of(originalRequest));
        when(requestRepository.save(any(Request.class))).thenAnswer(inv -> {
            Request r = inv.getArgument(0);
            r.setId(3L);
            return r;
        });

        var body = new CreateRequestBody(
                RequestType.LEAVE_MODIFICATION,
                LocalDate.of(2026, 7, 10),
                null, null, LeaveType.FULL_DAY, "日程変更", 5L);

        Request result = service.createRequest(1L, body);

        assertThat(result.getType()).isEqualTo(RequestType.LEAVE_MODIFICATION);
        assertThat(result.getOriginalRequestId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("休暇修正: 元申請がAPPROVEDでなければエラー")
    void createLeaveModification_originalNotApproved_throwsException() {
        var originalRequest = Request.builder()
                .id(5L).employeeId(1L).type(RequestType.LEAVE)
                .status(RequestStatus.PENDING).leaveType(LeaveType.FULL_DAY)
                .targetDate(LocalDate.of(2026, 7, 10)).build();
        when(requestRepository.findById(5L)).thenReturn(Optional.of(originalRequest));

        var body = new CreateRequestBody(
                RequestType.LEAVE_MODIFICATION,
                LocalDate.of(2026, 7, 10),
                null, null, LeaveType.FULL_DAY, "日程変更", 5L);

        assertThatThrownBy(() -> service.createRequest(1L, body))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("approve: 休暇申請を承認すると有休が消化される")
    void approve_leaveRequest_consumesBalance() {
        var request = Request.builder()
                .id(10L).employeeId(1L).approverId(99L)
                .type(RequestType.LEAVE).status(RequestStatus.PENDING)
                .leaveType(LeaveType.FULL_DAY).targetDate(LocalDate.of(2026, 7, 15))
                .build();
        when(requestRepository.findById(10L)).thenReturn(Optional.of(request));
        when(requestRepository.save(any(Request.class))).thenAnswer(inv -> inv.getArgument(0));

        service.approve(10L, 99L);

        verify(paidLeaveService).consume(1L, 2026, LeaveType.FULL_DAY);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.APPROVED);
    }

    @Test
    @DisplayName("approve: 休暇キャンセル承認で有休が戻される")
    void approve_leaveCancellation_restoresBalance() {
        var original = Request.builder()
                .id(5L).employeeId(1L).type(RequestType.LEAVE)
                .status(RequestStatus.APPROVED).leaveType(LeaveType.FULL_DAY)
                .targetDate(LocalDate.of(2026, 7, 10)).build();
        var request = Request.builder()
                .id(11L).employeeId(1L).approverId(99L)
                .type(RequestType.LEAVE_MODIFICATION).status(RequestStatus.PENDING)
                .leaveType(LeaveType.FULL_DAY).targetDate(LocalDate.of(2026, 7, 10))
                .originalRequestId(5L).build();
        when(requestRepository.findById(11L)).thenReturn(Optional.of(request));
        when(requestRepository.findById(5L)).thenReturn(Optional.of(original));
        when(requestRepository.save(any(Request.class))).thenAnswer(inv -> inv.getArgument(0));

        service.approve(11L, 99L);

        verify(paidLeaveService).restore(1L, 2026, LeaveType.FULL_DAY);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.APPROVED);
    }

    @Test
    @DisplayName("reject: ステータスがREJECTEDに変更される")
    void reject_updatesStatusOnly() {
        var request = Request.builder()
                .id(10L).employeeId(1L).approverId(99L)
                .type(RequestType.LEAVE).status(RequestStatus.PENDING)
                .leaveType(LeaveType.FULL_DAY).targetDate(LocalDate.of(2026, 7, 15))
                .build();
        when(requestRepository.findById(10L)).thenReturn(Optional.of(request));
        when(requestRepository.save(any(Request.class))).thenAnswer(inv -> inv.getArgument(0));

        service.reject(10L, 99L);

        assertThat(request.getStatus()).isEqualTo(RequestStatus.REJECTED);
        verify(paidLeaveService, never()).consume(any(), anyInt(), any());
    }
}
