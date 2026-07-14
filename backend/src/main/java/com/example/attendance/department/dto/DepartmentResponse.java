package com.example.attendance.department.dto;

public record DepartmentResponse(
        Long id,
        String name,
        ManagerInfo manager,
        int employeeCount
) {
    public record ManagerInfo(Long id, String name) {}
}
