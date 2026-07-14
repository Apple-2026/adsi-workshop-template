package com.example.attendance.department;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.department.dto.CreateDepartmentRequest;
import com.example.attendance.department.dto.DepartmentResponse;
import com.example.attendance.department.dto.UpdateDepartmentRequest;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeDepartmentRepository employeeDepartmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository,
                                 EmployeeDepartmentRepository employeeDepartmentRepository,
                                 EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeDepartmentRepository = employeeDepartmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        return toResponse(department);
    }

    @Override
    public DepartmentResponse create(CreateDepartmentRequest request) {
        if (departmentRepository.existsByName(request.name())) {
            throw new BusinessException("DUPLICATE_NAME", "この部署名は既に使用されています");
        }

        Department department = Department.builder()
                .name(request.name())
                .managerId(request.managerId())
                .build();
        department = departmentRepository.save(department);
        return toResponse(department);
    }

    @Override
    public DepartmentResponse update(Long id, UpdateDepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));

        department.setName(request.name());
        department.setManagerId(request.managerId());
        department = departmentRepository.save(department);
        return toResponse(department);
    }

    @Override
    public void delete(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));

        List<EmployeeDepartment> members = employeeDepartmentRepository.findByDepartmentId(id);
        if (!members.isEmpty()) {
            throw new BusinessException("HAS_EMPLOYEES", "所属社員が存在するため削除できません");
        }

        departmentRepository.delete(department);
    }

    private DepartmentResponse toResponse(Department department) {
        DepartmentResponse.ManagerInfo managerInfo = null;
        if (department.getManagerId() != null) {
            Employee manager = employeeRepository.findById(department.getManagerId()).orElse(null);
            if (manager != null) {
                managerInfo = new DepartmentResponse.ManagerInfo(manager.getId(), manager.getName());
            }
        }

        int employeeCount = employeeDepartmentRepository.findByDepartmentId(department.getId()).size();

        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                managerInfo,
                employeeCount
        );
    }
}
