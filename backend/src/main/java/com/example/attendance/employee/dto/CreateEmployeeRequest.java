package com.example.attendance.employee.dto;

import com.example.attendance.employee.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateEmployeeRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotNull Role role,
        boolean isManager,
        @NotNull @Size(min = 1) List<DepartmentAssignment> departments
) {
    public record DepartmentAssignment(Long departmentId, boolean isPrimary) {}
}
