package com.example.attendance.employee.dto;

import com.example.attendance.employee.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateEmployeeRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email String email,
        @NotNull Role role,
        boolean isManager,
        @NotNull @Size(min = 1) List<CreateEmployeeRequest.DepartmentAssignment> departments
) {}
