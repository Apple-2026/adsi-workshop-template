package com.example.attendance.department;

import com.example.attendance.department.dto.CreateDepartmentRequest;
import com.example.attendance.department.dto.DepartmentResponse;
import com.example.attendance.department.dto.UpdateDepartmentRequest;

import java.util.List;

public interface DepartmentService {

    List<DepartmentResponse> findAll();

    DepartmentResponse findById(Long id);

    DepartmentResponse create(CreateDepartmentRequest request);

    DepartmentResponse update(Long id, UpdateDepartmentRequest request);

    void delete(Long id);
}
