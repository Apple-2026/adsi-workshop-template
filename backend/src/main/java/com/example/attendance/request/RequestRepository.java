package com.example.attendance.request;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestRepository extends JpaRepository<Request, Long> {

    List<Request> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<Request> findByEmployeeIdAndStatusOrderByCreatedAtDesc(Long employeeId, RequestStatus status);

    List<Request> findByApproverIdAndStatusOrderByCreatedAtDesc(Long approverId, RequestStatus status);
}
