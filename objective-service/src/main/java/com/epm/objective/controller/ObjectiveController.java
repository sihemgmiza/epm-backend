package com.epm.objective.controller;

import com.epm.objective.dto.*;
import com.epm.objective.service.ObjectiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/objectives")
@RequiredArgsConstructor
@Tag(name = "Objectives", description = "SMART Objectives & OKR Management")
public class ObjectiveController {

    private final ObjectiveService objectiveService;

    // ========================================
    // CYCLE ENDPOINTS
    // ========================================
    
    @GetMapping("/cycles/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get cycle by ID")
    public ResponseEntity<ObjectiveCycleDTO> getCycleById(@PathVariable UUID id) {
        return ResponseEntity.ok(objectiveService.getCycleById(id));
    }
    
    @GetMapping("/cycles")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get all cycles with pagination")
    public ResponseEntity<Page<ObjectiveCycleDTO>> getAllCycles(
            @RequestParam(required = false) UUID organizationId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(objectiveService.getAllCycles(organizationId, pageable));
    }
    
    @GetMapping("/cycles/active")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get active cycles for organization")
    public ResponseEntity<List<ObjectiveCycleDTO>> getActiveCycles(
            @RequestParam(required = false) UUID organizationId) {
        return ResponseEntity.ok(objectiveService.getActiveCycles(organizationId));
    }
    
    @PostMapping("/cycles")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Create new objective cycle")
    public ResponseEntity<ObjectiveCycleDTO> createCycle(@Valid @RequestBody ObjectiveCycleCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(objectiveService.createCycle(dto));
    }
    
    @PatchMapping("/cycles/{id}/status")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Update cycle status")
    public ResponseEntity<ObjectiveCycleDTO> updateCycleStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        return ResponseEntity.ok(objectiveService.updateCycleStatus(id, status));
    }
    
    // ========================================
    // OBJECTIVE ENDPOINTS
    // ========================================
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get objective by ID")
    public ResponseEntity<ObjectiveDTO> getObjectiveById(@PathVariable UUID id) {
        return ResponseEntity.ok(objectiveService.getObjectiveById(id));
    }
    
    @GetMapping("/cycle/{cycleId}")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get all objectives for a cycle")
    public ResponseEntity<Page<ObjectiveDTO>> getObjectivesByCycle(
            @PathVariable UUID cycleId,
            @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(objectiveService.getObjectivesByCycle(cycleId, pageable));
    }
    
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get objectives for an employee in a cycle")
    public ResponseEntity<List<ObjectiveDTO>> getEmployeeObjectives(
            @PathVariable UUID employeeId,
            @RequestParam UUID cycleId) {
        return ResponseEntity.ok(objectiveService.getEmployeeObjectives(employeeId, cycleId));
    }
    
    @GetMapping("/team/{managerId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get team objectives for a manager")
    public ResponseEntity<List<ObjectiveDTO>> getTeamObjectives(
            @PathVariable UUID managerId,
            @RequestParam UUID cycleId) {
        return ResponseEntity.ok(objectiveService.getTeamObjectives(managerId, cycleId));
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Create new objective")
    public ResponseEntity<ObjectiveDTO> createObjective(@Valid @RequestBody ObjectiveCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(objectiveService.createObjective(dto));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Update objective")
    public ResponseEntity<ObjectiveDTO> updateObjective(
            @PathVariable UUID id,
            @Valid @RequestBody ObjectiveUpdateDTO dto) {
        return ResponseEntity.ok(objectiveService.updateObjective(id, dto));
    }
    
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER')")
    @Operation(summary = "Submit objective for validation")
    public ResponseEntity<ObjectiveDTO> submitForValidation(@PathVariable UUID id) {
        return ResponseEntity.ok(objectiveService.submitForValidation(id));
    }
    
    @PostMapping("/{id}/validate")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Validate or reject objective")
    public ResponseEntity<ObjectiveDTO> validateObjective(
            @PathVariable UUID id,
            @RequestParam UUID validatorId,
            @RequestParam boolean approved,
            @RequestParam(required = false) String comment) {
        return ResponseEntity.ok(objectiveService.validateObjective(id, validatorId, approved, comment));
    }
    
    // ========================================
    // PROGRESS ENDPOINTS
    // ========================================
    
    @PostMapping("/{id}/progress")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Update objective progress")
    public ResponseEntity<ObjectiveDTO> updateProgress(
            @PathVariable UUID id,
            @Valid @RequestBody ProgressUpdateDTO dto) {
        return ResponseEntity.ok(objectiveService.updateProgress(id, dto));
    }
    
    // ========================================
    // KEY RESULT ENDPOINTS
    // ========================================
    
    @PostMapping("/{objectiveId}/key-results")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Create key result for objective")
    public ResponseEntity<KeyResultDTO> createKeyResult(
            @PathVariable UUID objectiveId,
            @Valid @RequestBody KeyResultCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(objectiveService.createKeyResult(objectiveId, dto));
    }
    
    @PatchMapping("/key-results/{keyResultId}/value")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Update key result value")
    public ResponseEntity<KeyResultDTO> updateKeyResultValue(
            @PathVariable UUID keyResultId,
            @RequestParam BigDecimal newValue,
            @RequestParam UUID updatedBy,
            @RequestParam(required = false) String comment) {
        return ResponseEntity.ok(
            objectiveService.updateKeyResultValue(keyResultId, newValue, updatedBy, comment));
    }
    
    // ========================================
    // TEMPLATE ENDPOINTS
    // ========================================
    
    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get objective templates")
    public ResponseEntity<List<ObjectiveTemplateDTO>> getTemplates(
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID jobFamilyId) {
        return ResponseEntity.ok(objectiveService.getTemplates(departmentId, jobFamilyId));
    }
    
    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Create objective template")
    public ResponseEntity<ObjectiveTemplateDTO> createTemplate(
            @Valid @RequestBody ObjectiveTemplateCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(objectiveService.createTemplate(dto));
    }
    
    // ========================================
    // DASHBOARD ENDPOINTS
    // ========================================
    
    @GetMapping("/dashboard/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get employee objectives dashboard")
    public ResponseEntity<ObjectiveDashboardDTO> getEmployeeDashboard(
            @PathVariable UUID employeeId,
            @RequestParam UUID cycleId) {
        return ResponseEntity.ok(objectiveService.getEmployeeDashboard(employeeId, cycleId));
    }
    
    @GetMapping("/dashboard/team/{managerId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get team objectives dashboard")
    public ResponseEntity<TeamObjectiveDashboardDTO> getTeamDashboard(
            @PathVariable UUID managerId,
            @RequestParam UUID cycleId) {
        return ResponseEntity.ok(objectiveService.getTeamDashboard(managerId, cycleId));
    }
    
    // ========================================
    // VALIDATION ENDPOINTS
    // ========================================
    
    @PostMapping("/employee/{employeeId}/validate-complete")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Validate employee has complete set of objectives")
    public ResponseEntity<Void> validateEmployeeObjectivesComplete(
            @PathVariable UUID employeeId,
            @RequestParam UUID cycleId) {
        objectiveService.validateEmployeeObjectivesComplete(employeeId, cycleId);
        return ResponseEntity.ok().build();
    }
}
