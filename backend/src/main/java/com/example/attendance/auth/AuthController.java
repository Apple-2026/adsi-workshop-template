package com.example.attendance.auth;

import com.example.attendance.auth.dto.LoginRequest;
import com.example.attendance.auth.dto.UserResponse;
import com.example.attendance.common.dto.ErrorResponse;
import com.example.attendance.department.Department;
import com.example.attendance.department.DepartmentRepository;
import com.example.attendance.department.EmployeeDepartment;
import com.example.attendance.department.EmployeeDepartmentRepository;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String SESSION_USER_ID = "userId";

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeDepartmentRepository employeeDepartmentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(EmployeeRepository employeeRepository,
                          DepartmentRepository departmentRepository,
                          EmployeeDepartmentRepository employeeDepartmentRepository,
                          PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.employeeDepartmentRepository = employeeDepartmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        Employee employee = employeeRepository.findByEmail(request.email()).orElse(null);

        if (employee == null || !passwordEncoder.matches(request.password(), employee.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponse.of("AUTHENTICATION_FAILED", "メールアドレスまたはパスワードが正しくありません"));
        }

        if (!employee.isActive()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponse.of("AUTHENTICATION_FAILED", "メールアドレスまたはパスワードが正しくありません"));
        }

        session.setAttribute(SESSION_USER_ID, employee.getId());
        return ResponseEntity.ok(toUserResponse(employee));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponse.of("NOT_AUTHENTICATED", "ログインしていません"));
        }

        Employee employee = employeeRepository.findById(userId).orElse(null);
        if (employee == null || !employee.isActive()) {
            session.invalidate();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErrorResponse.of("NOT_AUTHENTICATED", "ログインしていません"));
        }

        return ResponseEntity.ok(toUserResponse(employee));
    }

    private UserResponse toUserResponse(Employee employee) {
        UserResponse.PrimaryDepartment primaryDept = null;
        EmployeeDepartment ed = employeeDepartmentRepository
                .findByEmployeeIdAndIsPrimaryTrue(employee.getId())
                .orElse(null);
        if (ed != null) {
            Department dept = departmentRepository.findById(ed.getDepartmentId()).orElse(null);
            if (dept != null) {
                primaryDept = new UserResponse.PrimaryDepartment(dept.getId(), dept.getName());
            }
        }

        return new UserResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getRole(),
                employee.isManager(),
                primaryDept
        );
    }
}
