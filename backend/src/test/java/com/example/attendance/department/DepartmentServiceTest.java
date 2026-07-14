package com.example.attendance.department;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.department.dto.CreateDepartmentRequest;
import com.example.attendance.department.dto.DepartmentResponse;
import com.example.attendance.employee.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private EmployeeDepartmentRepository employeeDepartmentRepository;
    @Mock
    private EmployeeRepository employeeRepository;

    private DepartmentServiceImpl departmentService;

    @BeforeEach
    void setUp() {
        departmentService = new DepartmentServiceImpl(
                departmentRepository, employeeDepartmentRepository, employeeRepository);
    }

    @Test
    @DisplayName("部署作成: 正常な入力で部署が作成される")
    void create_validInput_returnsDepartment() {
        var request = new CreateDepartmentRequest("開発部", null);

        when(departmentRepository.existsByName("開発部")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenAnswer(inv -> {
            Department d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });
        when(employeeDepartmentRepository.findByDepartmentId(1L)).thenReturn(List.of());

        DepartmentResponse result = departmentService.create(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("開発部");
        assertThat(result.employeeCount()).isZero();
    }

    @Test
    @DisplayName("部署作成: 部署名重複でエラー")
    void create_duplicateName_throwsException() {
        var request = new CreateDepartmentRequest("開発部", null);
        when(departmentRepository.existsByName("開発部")).thenReturn(true);

        assertThatThrownBy(() -> departmentService.create(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("部署削除: 所属社員なしで正常削除")
    void delete_noEmployees_succeeds() {
        Department dept = Department.builder().id(1L).name("開発部").build();
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(dept));
        when(employeeDepartmentRepository.findByDepartmentId(1L)).thenReturn(List.of());

        departmentService.delete(1L);

        verify(departmentRepository).delete(dept);
    }

    @Test
    @DisplayName("部署削除: 所属社員ありでエラー")
    void delete_hasEmployees_throwsException() {
        Department dept = Department.builder().id(1L).name("開発部").build();
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(dept));
        when(employeeDepartmentRepository.findByDepartmentId(1L))
                .thenReturn(List.of(EmployeeDepartment.builder().build()));

        assertThatThrownBy(() -> departmentService.delete(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("部署削除: 存在しないIDで404エラー")
    void delete_nonExistingId_throwsNotFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
