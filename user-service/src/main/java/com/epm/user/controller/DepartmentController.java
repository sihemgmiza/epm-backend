package com.epm.user.controller;

import com.epm.common.dto.ApiResponse;
import com.epm.common.dto.PageDTO;
import com.epm.user.dto.*;
import com.epm.user.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Departments", description = "Department management APIs")
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all departments")
    public ResponseEntity<ApiResponse<List<DepartmentDTO>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(departmentService.findAll()));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Search departments")
    public ResponseEntity<ApiResponse<PageDTO<DepartmentDTO>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<DepartmentDTO> result = departmentService.search(search, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(PageDTO.from(result)));
    }

    @GetMapping("/tree")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get department tree structure")
    public ResponseEntity<ApiResponse<List<DepartmentTreeDTO>>> getTree() {
        return ResponseEntity.ok(ApiResponse.success(departmentService.getTree()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<ApiResponse<DepartmentDTO>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(departmentService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Create department")
    public ResponseEntity<ApiResponse<DepartmentDTO>> create(@Valid @RequestBody DepartmentCreateDTO dto) {
        DepartmentDTO created = departmentService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(created, "Department created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Update department")
    public ResponseEntity<ApiResponse<DepartmentDTO>> update(
            @PathVariable UUID id,
            @Valid @RequestBody DepartmentUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(departmentService.update(id, dto), "Department updated"));
    }
}
