package com.example.attendance.employee.dto;

import com.example.attendance.employee.Role;

import java.util.List;

public record EmployeeResponse(
        Long id,
        String name,
        String email,
        Role role,
        boolean isManager,
        boolean active,
        List<DepartmentInfo> departments
) {
    public record DepartmentInfo(Long id, String name, boolean isPrimary) {}
}
