package com.epm.user.controller;

import com.epm.common.dto.ApiResponse;
import com.epm.common.dto.PageDTO;
import com.epm.user.dto.EmployeeCreateDTO;
import com.epm.user.dto.EmployeeDTO;
import com.epm.user.dto.EmployeeUpdateDTO;
import com.epm.user.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management APIs")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "List employees", description = "Get paginated list with optional filtering")
    public ResponseEntity<ApiResponse<PageDTO<EmployeeDTO>>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "lastName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EmployeeDTO> result = employeeService.findAll(search, departmentId, isActive, pageable);

        return ResponseEntity.ok(ApiResponse.success(PageDTO.from(result)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<ApiResponse<EmployeeDTO>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.findById(id)));
    }

    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Get employees by department")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> findByDepartment(
            @PathVariable UUID departmentId) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.findByDepartment(departmentId)));
    }

    @GetMapping("/{managerId}/direct-reports")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Get direct reports")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> findDirectReports(
            @PathVariable UUID managerId) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.findDirectReports(managerId)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Create employee")
    public ResponseEntity<ApiResponse<EmployeeDTO>> create(@Valid @RequestBody EmployeeCreateDTO dto) {
        EmployeeDTO created = employeeService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(created, "Employee created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Update employee")
    public ResponseEntity<ApiResponse<EmployeeDTO>> update(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.update(id, dto), "Employee updated"));
    }
}
