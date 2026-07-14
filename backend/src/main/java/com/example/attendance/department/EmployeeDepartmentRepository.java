package com.example.attendance.department;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeDepartmentRepository extends JpaRepository<EmployeeDepartment, Long> {

    List<EmployeeDepartment> findByEmployeeId(Long employeeId);

    Optional<EmployeeDepartment> findByEmployeeIdAndIsPrimaryTrue(Long employeeId);

    List<EmployeeDepartment> findByDepartmentId(Long departmentId);

    void deleteByEmployeeId(Long employeeId);
}
