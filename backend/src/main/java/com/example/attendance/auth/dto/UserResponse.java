package com.example.attendance.auth.dto;

import com.example.attendance.employee.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        boolean isManager,
        PrimaryDepartment primaryDepartment
) {
    public record PrimaryDepartment(Long id, String name) {}
}
