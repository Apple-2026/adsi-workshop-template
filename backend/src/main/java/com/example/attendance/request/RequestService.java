package com.example.attendance.request;

import com.example.attendance.request.dto.CreateRequestBody;

import java.util.List;

public interface RequestService {

    Request createRequest(Long employeeId, CreateRequestBody body);

    List<Request> getMyRequests(Long employeeId, RequestStatus status);

    List<Request> getPendingApprovals(Long approverId);

    Request approve(Long requestId, Long approverId);

    Request reject(Long requestId, Long approverId);
}
