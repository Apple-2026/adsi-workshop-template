package com.example.attendance.employee;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.department.DepartmentRepository;
import com.example.attendance.department.EmployeeDepartmentRepository;
import com.example.attendance.employee.dto.CreateEmployeeRequest;
import com.example.attendance.employee.dto.EmployeeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private EmployeeDepartmentRepository employeeDepartmentRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeServiceImpl(
                employeeRepository, departmentRepository,
                employeeDepartmentRepository, passwordEncoder);
    }

    @Test
    @DisplayName("社員登録: 正常な入力で社員が作成される")
    void create_validInput_returnsEmployee() {
        var request = new CreateEmployeeRequest(
                "田中太郎", "tanaka@example.com", "password123",
                Role.EMPLOYEE, false,
                List.of(new CreateEmployeeRequest.DepartmentAssignment(1L, true)));

        when(employeeRepository.existsByEmail("tanaka@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });
        when(employeeDepartmentRepository.findByEmployeeId(1L)).thenReturn(List.of());

        EmployeeResponse result = employeeService.create(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("田中太郎");
        assertThat(result.email()).isEqualTo("tanaka@example.com");
    }

    @Test
    @DisplayName("社員登録: メールアドレス重複でエラー")
    void create_duplicateEmail_throwsException() {
        var request = new CreateEmployeeRequest(
                "田中太郎", "tanaka@example.com", "password123",
                Role.EMPLOYEE, false,
                List.of(new CreateEmployeeRequest.DepartmentAssignment(1L, true)));

        when(employeeRepository.existsByEmail("tanaka@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("退職処理: 存在する社員のactiveがfalseになる")
    void deactivate_existingId_setsActiveFalse() {
        Employee employee = Employee.builder().id(1L).name("田中").active(true).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any())).thenReturn(employee);

        employeeService.deactivate(1L);

        assertThat(employee.isActive()).isFalse();
        verify(employeeRepository).save(employee);
    }

    @Test
    @DisplayName("退職処理: 存在しないIDで404エラー")
    void deactivate_nonExistingId_throwsNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deactivate(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
