package com.epm.user.service;

import com.epm.common.exception.DuplicateResourceException;
import com.epm.common.exception.ResourceNotFoundException;
import com.epm.user.dto.*;
import com.epm.user.entity.Department;
import com.epm.user.entity.Employee;
import com.epm.user.repository.DepartmentRepository;
import com.epm.user.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public Page<EmployeeDTO> findAll(String search, UUID departmentId, Boolean isActive, Pageable pageable) {
        return employeeRepository.search(search, departmentId, isActive, pageable)
            .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public EmployeeDTO findById(UUID id) {
        return employeeRepository.findById(id)
            .map(this::mapToDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO> findByDepartment(UUID departmentId) {
        return employeeRepository.findByDepartmentId(departmentId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO> findDirectReports(UUID managerId) {
        return employeeRepository.findByManagerId(managerId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public EmployeeDTO create(EmployeeCreateDTO dto) {
        if (employeeRepository.existsByEmployeeCode(dto.getEmployeeCode())) {
            throw new DuplicateResourceException("Employee", "employeeCode", dto.getEmployeeCode());
        }
        if (dto.getEmail() != null && employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Employee", "email", dto.getEmail());
        }

        Employee employee = Employee.builder()
            .employeeCode(dto.getEmployeeCode())
            .firstName(dto.getFirstName())
            .lastName(dto.getLastName())
            .email(dto.getEmail())
            .jobTitle(dto.getJobTitle())
            .hireDate(dto.getHireDate())
            .odooUserId(dto.getOdooUserId())
            .isActive(true)
            .build();

        if (dto.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", dto.getDepartmentId()));
            employee.setDepartment(dept);
        }

        if (dto.getManagerId() != null) {
            Employee manager = employeeRepository.findById(dto.getManagerId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", dto.getManagerId()));
            employee.setManager(manager);
        }

        Employee saved = employeeRepository.save(employee);
        log.info("Created employee: {} - {}", saved.getEmployeeCode(), saved.getFullName());
        return mapToDTO(saved);
    }

    @Transactional
    public EmployeeDTO update(UUID id, EmployeeUpdateDTO dto) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        if (dto.getFirstName() != null) employee.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) employee.setLastName(dto.getLastName());
        if (dto.getJobTitle() != null) employee.setJobTitle(dto.getJobTitle());
        if (dto.getIsActive() != null) employee.setIsActive(dto.getIsActive());
        if (dto.getOdooUserId() != null) employee.setOdooUserId(dto.getOdooUserId());

        if (dto.getEmail() != null && !dto.getEmail().equals(employee.getEmail())) {
            if (employeeRepository.existsByEmail(dto.getEmail())) {
                throw new DuplicateResourceException("Employee", "email", dto.getEmail());
            }
            employee.setEmail(dto.getEmail());
        }

        if (dto.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", dto.getDepartmentId()));
            employee.setDepartment(dept);
        }

        if (dto.getManagerId() != null) {
            Employee manager = employeeRepository.findById(dto.getManagerId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", dto.getManagerId()));
            employee.setManager(manager);
        }

        Employee saved = employeeRepository.save(employee);
        log.info("Updated employee: {}", saved.getEmployeeCode());
        return mapToDTO(saved);
    }

    private EmployeeDTO mapToDTO(Employee e) {
        EmployeeDTO.EmployeeDTOBuilder builder = EmployeeDTO.builder()
            .id(e.getId())
            .employeeCode(e.getEmployeeCode())
            .firstName(e.getFirstName())
            .lastName(e.getLastName())
            .fullName(e.getFullName())
            .email(e.getEmail())
            .jobTitle(e.getJobTitle())
            .hireDate(e.getHireDate())
            .isActive(e.getIsActive())
            .odooUserId(e.getOdooUserId())
            .hasSystemUser(e.getSysUser() != null)
            .createdAt(e.getCreatedAt())
            .updatedAt(e.getUpdatedAt());

        if (e.getDepartment() != null) {
            builder.department(DepartmentSummaryDTO.builder()
                .id(e.getDepartment().getId())
                .deptCode(e.getDepartment().getDeptCode())
                .deptName(e.getDepartment().getDeptName())
                .build());
        }

        if (e.getManager() != null) {
            builder.manager(EmployeeSummaryDTO.builder()
                .id(e.getManager().getId())
                .employeeCode(e.getManager().getEmployeeCode())
                .firstName(e.getManager().getFirstName())
                .lastName(e.getManager().getLastName())
                .fullName(e.getManager().getFullName())
                .build());
        }

        return builder.build();
    }
}
