package com.example.attendance.employee;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.department.Department;
import com.example.attendance.department.DepartmentRepository;
import com.example.attendance.department.EmployeeDepartment;
import com.example.attendance.department.EmployeeDepartmentRepository;
import com.example.attendance.employee.dto.CreateEmployeeRequest;
import com.example.attendance.employee.dto.EmployeeResponse;
import com.example.attendance.employee.dto.UpdateEmployeeRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeDepartmentRepository employeeDepartmentRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository,
                               EmployeeDepartmentRepository employeeDepartmentRepository,
                               PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.employeeDepartmentRepository = employeeDepartmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(boolean includeInactive) {
        List<Employee> employees = includeInactive
                ? employeeRepository.findAll()
                : employeeRepository.findByActiveTrue();
        return employees.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return toResponse(employee);
    }

    @Override
    public EmployeeResponse create(CreateEmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.email())) {
            throw new BusinessException("DUPLICATE_EMAIL", "このメールアドレスは既に使用されています");
        }

        Employee employee = Employee.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .isManager(request.isManager())
                .build();
        employee = employeeRepository.save(employee);

        saveEmployeeDepartments(employee.getId(), request.departments());

        return toResponse(employee);
    }

    @Override
    public EmployeeResponse update(Long id, UpdateEmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        if (!employee.getEmail().equals(request.email())
                && employeeRepository.existsByEmail(request.email())) {
            throw new BusinessException("DUPLICATE_EMAIL", "このメールアドレスは既に使用されています");
        }

        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setRole(request.role());
        employee.setManager(request.isManager());
        employee = employeeRepository.save(employee);

        employeeDepartmentRepository.deleteByEmployeeId(id);
        saveEmployeeDepartments(id, request.departments().stream()
                .map(d -> new CreateEmployeeRequest.DepartmentAssignment(d.departmentId(), d.isPrimary()))
                .toList());

        return toResponse(employee);
    }

    @Override
    public void deactivate(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    private void saveEmployeeDepartments(Long employeeId,
                                         List<CreateEmployeeRequest.DepartmentAssignment> departments) {
        for (CreateEmployeeRequest.DepartmentAssignment dept : departments) {
            EmployeeDepartment ed = EmployeeDepartment.builder()
                    .employeeId(employeeId)
                    .departmentId(dept.departmentId())
                    .isPrimary(dept.isPrimary())
                    .build();
            employeeDepartmentRepository.save(ed);
        }
    }

    private EmployeeResponse toResponse(Employee employee) {
        List<EmployeeDepartment> depts = employeeDepartmentRepository.findByEmployeeId(employee.getId());
        List<EmployeeResponse.DepartmentInfo> deptInfos = depts.stream()
                .map(ed -> {
                    Department dept = departmentRepository.findById(ed.getDepartmentId()).orElse(null);
                    String deptName = dept != null ? dept.getName() : "";
                    return new EmployeeResponse.DepartmentInfo(ed.getDepartmentId(), deptName, ed.isPrimary());
                })
                .toList();

        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getRole(),
                employee.isManager(),
                employee.isActive(),
                deptInfos
        );
    }
}
