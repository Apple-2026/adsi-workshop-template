package com.example.attendance.request;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.department.Department;
import com.example.attendance.department.DepartmentRepository;
import com.example.attendance.department.EmployeeDepartment;
import com.example.attendance.department.EmployeeDepartmentRepository;
import com.example.attendance.paidleave.PaidLeaveService;
import com.example.attendance.request.dto.CreateRequestBody;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;
    private final PaidLeaveService paidLeaveService;
    private final EmployeeDepartmentRepository employeeDepartmentRepository;
    private final DepartmentRepository departmentRepository;

    public RequestServiceImpl(RequestRepository requestRepository,
                              PaidLeaveService paidLeaveService,
                              EmployeeDepartmentRepository employeeDepartmentRepository,
                              DepartmentRepository departmentRepository) {
        this.requestRepository = requestRepository;
        this.paidLeaveService = paidLeaveService;
        this.employeeDepartmentRepository = employeeDepartmentRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public Request createRequest(Long employeeId, CreateRequestBody body) {
        switch (body.type()) {
            case ATTENDANCE_CORRECTION -> validateAttendanceCorrection(body);
            case LEAVE -> validateLeaveRequest(employeeId, body);
            case LEAVE_MODIFICATION -> validateLeaveModification(employeeId, body);
        }

        Long approverId = resolveApprover(employeeId);

        Request request = Request.builder()
                .employeeId(employeeId)
                .approverId(approverId)
                .type(body.type())
                .targetDate(body.targetDate())
                .correctedClockIn(body.correctedClockIn())
                .correctedClockOut(body.correctedClockOut())
                .leaveType(body.leaveType())
                .reason(body.reason())
                .originalRequestId(body.originalRequestId())
                .build();

        return requestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Request> getMyRequests(Long employeeId, RequestStatus status) {
        if (status != null) {
            return requestRepository.findByEmployeeIdAndStatusOrderByCreatedAtDesc(employeeId, status);
        }
        return requestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Request> getPendingApprovals(Long approverId) {
        return requestRepository.findByApproverIdAndStatusOrderByCreatedAtDesc(approverId, RequestStatus.PENDING);
    }

    @Override
    public Request approve(Long requestId, Long approverId) {
        Request request = findRequestForApproval(requestId, approverId);
        request.setStatus(RequestStatus.APPROVED);

        if (request.getType() == RequestType.LEAVE) {
            int fiscalYear = request.getTargetDate().getYear();
            paidLeaveService.consume(request.getEmployeeId(), fiscalYear, request.getLeaveType());
        } else if (request.getType() == RequestType.LEAVE_MODIFICATION) {
            int fiscalYear = request.getTargetDate().getYear();
            Request original = requestRepository.findById(request.getOriginalRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Request", request.getOriginalRequestId()));
            paidLeaveService.restore(request.getEmployeeId(), fiscalYear, original.getLeaveType());
        }

        return requestRepository.save(request);
    }

    @Override
    public Request reject(Long requestId, Long approverId) {
        Request request = findRequestForApproval(requestId, approverId);
        request.setStatus(RequestStatus.REJECTED);
        return requestRepository.save(request);
    }

    private Request findRequestForApproval(Long requestId, Long approverId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request", requestId));
        if (!request.getApproverId().equals(approverId)) {
            throw new BusinessException("FORBIDDEN", "この申請を承認する権限がありません");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException("ALREADY_PROCESSED", "この申請は既に処理されています");
        }
        return request;
    }

    private void validateAttendanceCorrection(CreateRequestBody body) {
        if (body.reason() == null || body.reason().isBlank()) {
            throw new BusinessException("REASON_REQUIRED", "勤怠修正申請には理由が必須です");
        }
    }

    private void validateLeaveRequest(Long employeeId, CreateRequestBody body) {
        int fiscalYear = body.targetDate().getYear();
        if (!paidLeaveService.hasEnoughBalance(employeeId, fiscalYear, body.leaveType())) {
            throw new BusinessException("INSUFFICIENT_BALANCE", "有休残日数が不足しています");
        }
    }

    private void validateLeaveModification(Long employeeId, CreateRequestBody body) {
        if (body.originalRequestId() == null) {
            throw new BusinessException("ORIGINAL_REQUEST_REQUIRED", "元申請IDが必要です");
        }
        Request original = requestRepository.findById(body.originalRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Request", body.originalRequestId()));
        if (original.getStatus() != RequestStatus.APPROVED) {
            throw new BusinessException("ORIGINAL_NOT_APPROVED", "元申請が承認されていません");
        }
    }

    private Long resolveApprover(Long employeeId) {
        return employeeDepartmentRepository.findByEmployeeIdAndIsPrimaryTrue(employeeId)
                .map(EmployeeDepartment::getDepartmentId)
                .flatMap(departmentRepository::findById)
                .map(Department::getManagerId)
                .orElse(null);
    }
}
