package com.epm.user.controller;

import com.epm.common.dto.ApiResponse;
import com.epm.common.dto.PageDTO;
import com.epm.user.dto.RoleCreateDTO;
import com.epm.user.dto.RoleDTO;
import com.epm.user.dto.RoleUpdateDTO;
import com.epm.user.service.RoleService;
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
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Role management APIs")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "List all active roles")
    public ResponseEntity<ApiResponse<List<RoleDTO>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(roleService.findAll()));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Search roles")
    public ResponseEntity<ApiResponse<PageDTO<RoleDTO>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<RoleDTO> result = roleService.search(search, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(PageDTO.from(result)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get role by ID")
    public ResponseEntity<ApiResponse<RoleDTO>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(roleService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create role")
    public ResponseEntity<ApiResponse<RoleDTO>> create(@Valid @RequestBody RoleCreateDTO dto) {
        RoleDTO created = roleService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(created, "Role created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update role")
    public ResponseEntity<ApiResponse<RoleDTO>> update(
            @PathVariable UUID id,
            @Valid @RequestBody RoleUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(roleService.update(id, dto), "Role updated"));
    }
}
