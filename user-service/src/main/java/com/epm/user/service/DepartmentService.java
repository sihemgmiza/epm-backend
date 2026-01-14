package com.epm.user.service;

import com.epm.common.exception.DuplicateResourceException;
import com.epm.common.exception.ResourceNotFoundException;
import com.epm.common.exception.ValidationException;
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
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<DepartmentDTO> findAll() {
        return departmentRepository.findAllActive().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<DepartmentDTO> search(String search, Pageable pageable) {
        return departmentRepository.search(search, pageable).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public DepartmentDTO findById(UUID id) {
        return departmentRepository.findByIdWithChildren(id)
            .map(this::mapToDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }

    @Transactional(readOnly = true)
    public List<DepartmentTreeDTO> getTree() {
        List<Department> roots = departmentRepository.findRootDepartments();
        return roots.stream()
            .map(this::buildTree)
            .collect(Collectors.toList());
    }

    @Transactional
    public DepartmentDTO create(DepartmentCreateDTO dto) {
        if (departmentRepository.existsByDeptCode(dto.getDeptCode())) {
            throw new DuplicateResourceException("Department", "deptCode", dto.getDeptCode());
        }

        Department dept = Department.builder()
            .deptCode(dto.getDeptCode())
            .deptName(dto.getDeptName())
            .isActive(true)
            .build();

        if (dto.getParentId() != null) {
            Department parent = departmentRepository.findById(dto.getParentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", dto.getParentId()));
            dept.setParent(parent);
        }

        if (dto.getManagerId() != null) {
            Employee manager = employeeRepository.findById(dto.getManagerId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", dto.getManagerId()));
            dept.setManager(manager);
        }

        Department saved = departmentRepository.save(dept);
        log.info("Created department: {}", saved.getDeptCode());
        return mapToDTO(saved);
    }

    @Transactional
    public DepartmentDTO update(UUID id, DepartmentUpdateDTO dto) {
        Department dept = departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));

        if (dto.getDeptName() != null) dept.setDeptName(dto.getDeptName());
        if (dto.getIsActive() != null) dept.setIsActive(dto.getIsActive());

        if (dto.getParentId() != null) {
            if (dto.getParentId().equals(id)) {
                throw new ValidationException("Department cannot be its own parent");
            }
            Department parent = departmentRepository.findById(dto.getParentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", dto.getParentId()));
            dept.setParent(parent);
        }

        if (dto.getManagerId() != null) {
            Employee manager = employeeRepository.findById(dto.getManagerId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", dto.getManagerId()));
            dept.setManager(manager);
        }

        Department saved = departmentRepository.save(dept);
        log.info("Updated department: {}", saved.getDeptCode());
        return mapToDTO(saved);
    }

    private DepartmentDTO mapToDTO(Department d) {
        DepartmentDTO.DepartmentDTOBuilder builder = DepartmentDTO.builder()
            .id(d.getId())
            .deptCode(d.getDeptCode())
            .deptName(d.getDeptName())
            .isActive(d.getIsActive())
            .employeeCount((int) departmentRepository.countEmployees(d.getId()))
            .createdAt(d.getCreatedAt())
            .updatedAt(d.getUpdatedAt());

        if (d.getParent() != null) {
            builder.parent(DepartmentSummaryDTO.builder()
                .id(d.getParent().getId())
                .deptCode(d.getParent().getDeptCode())
                .deptName(d.getParent().getDeptName())
                .build());
        }

        if (d.getManager() != null) {
            builder.manager(EmployeeSummaryDTO.builder()
                .id(d.getManager().getId())
                .employeeCode(d.getManager().getEmployeeCode())
                .firstName(d.getManager().getFirstName())
                .lastName(d.getManager().getLastName())
                .fullName(d.getManager().getFullName())
                .build());
        }

        if (d.getChildren() != null) {
            builder.children(d.getChildren().stream()
                .filter(Department::getIsActive)
                .map(c -> DepartmentSummaryDTO.builder()
                    .id(c.getId())
                    .deptCode(c.getDeptCode())
                    .deptName(c.getDeptName())
                    .build())
                .collect(Collectors.toList()));
        }

        return builder.build();
    }

    private DepartmentTreeDTO buildTree(Department d) {
        return DepartmentTreeDTO.builder()
            .id(d.getId())
            .deptCode(d.getDeptCode())
            .deptName(d.getDeptName())
            .employeeCount((int) departmentRepository.countEmployees(d.getId()))
            .manager(d.getManager() != null ? EmployeeSummaryDTO.builder()
                .id(d.getManager().getId())
                .firstName(d.getManager().getFirstName())
                .lastName(d.getManager().getLastName())
                .fullName(d.getManager().getFullName())
                .build() : null)
            .children(departmentRepository.findByParentId(d.getId()).stream()
                .map(this::buildTree)
                .collect(Collectors.toList()))
            .build();
    }
}
