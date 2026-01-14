package com.epm.career.controller;

import com.epm.career.dto.*;
import com.epm.career.service.CareerService;
import com.epm.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/careers")
@RequiredArgsConstructor
@Tag(name = "Career Management", description = "Career ladders, filières and progression management")
public class CareerController {

    private final CareerService careerService;

    // ============ FILIÈRE ENDPOINTS ============

    @GetMapping("/filieres")
    @Operation(summary = "Get all active filières")
    public ResponseEntity<ApiResponse<List<FiliereDTO>>> getAllFilieres() {
        return ResponseEntity.ok(ApiResponse.success(careerService.getAllFilieres()));
    }

    @GetMapping("/filieres/{id}")
    @Operation(summary = "Get filière by ID with ladders")
    public ResponseEntity<ApiResponse<FiliereDTO>> getFiliereById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(careerService.getFiliereById(id)));
    }

    @PostMapping("/filieres")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    @Operation(summary = "Create new filière")
    public ResponseEntity<ApiResponse<FiliereDTO>> createFiliere(@Valid @RequestBody FiliereCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(careerService.createFiliere(dto)));
    }

    @PutMapping("/filieres/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    @Operation(summary = "Update filière")
    public ResponseEntity<ApiResponse<FiliereDTO>> updateFiliere(
            @PathVariable UUID id,
            @Valid @RequestBody FiliereUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(careerService.updateFiliere(id, dto)));
    }

    // ============ LADDER ENDPOINTS ============

    @GetMapping("/ladders/{id}")
    @Operation(summary = "Get ladder by ID with steps and competencies")
    public ResponseEntity<ApiResponse<LadderDTO>> getLadderById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(careerService.getLadderById(id)));
    }

    @GetMapping("/filieres/{filiereId}/ladders")
    @Operation(summary = "Get ladders by filière")
    public ResponseEntity<ApiResponse<List<LadderDTO>>> getLaddersByFiliere(@PathVariable UUID filiereId) {
        return ResponseEntity.ok(ApiResponse.success(careerService.getLaddersByFiliere(filiereId)));
    }

    @PostMapping("/ladders")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    @Operation(summary = "Create new ladder")
    public ResponseEntity<ApiResponse<LadderDTO>> createLadder(@Valid @RequestBody LadderCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(careerService.createLadder(dto)));
    }

    // ============ STEP ENDPOINTS ============

    @GetMapping("/steps/{id}")
    @Operation(summary = "Get step by ID with required competencies")
    public ResponseEntity<ApiResponse<LadderStepDTO>> getStepById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(careerService.getStepById(id)));
    }

    @PostMapping("/steps")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    @Operation(summary = "Create new ladder step")
    public ResponseEntity<ApiResponse<LadderStepDTO>> createStep(@Valid @RequestBody LadderStepCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(careerService.createStep(dto)));
    }

    @PostMapping("/steps/{stepId}/competencies")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    @Operation(summary = "Add required competency to step")
    public ResponseEntity<ApiResponse<Void>> addCompetencyToStep(
            @PathVariable UUID stepId,
            @Valid @RequestBody StepCompetencyCreateDTO dto) {
        careerService.addCompetencyToStep(stepId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(null));
    }

    // ============ EMPLOYEE POSITION ENDPOINTS ============

    @GetMapping("/positions/employee/{employeeId}")
    @Operation(summary = "Get employee's career position")
    public ResponseEntity<ApiResponse<EmployeeCareerPositionDTO>> getEmployeePosition(
            @PathVariable UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(careerService.getEmployeePosition(employeeId)));
    }

    @PostMapping("/positions")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Assign initial career position to employee")
    public ResponseEntity<ApiResponse<EmployeeCareerPositionDTO>> assignPosition(
            @Valid @RequestBody CareerPositionCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(careerService.assignPosition(dto)));
    }

    // ============ TRIPLE SCORE ENDPOINTS ============

    @GetMapping("/scores/triple/{employeeId}/step/{stepId}")
    @Operation(summary = "Calculate Triple Score for employee at specific step")
    public ResponseEntity<ApiResponse<TripleScoreDTO>> calculateTripleScore(
            @PathVariable UUID employeeId,
            @PathVariable UUID stepId) {
        return ResponseEntity.ok(ApiResponse.success(careerService.calculateTripleScore(employeeId, stepId)));
    }

    // ============ PROGRESSION ENDPOINTS ============

    @PostMapping("/progressions")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Record career progression (promotion, lateral move, etc.)")
    public ResponseEntity<ApiResponse<ProgressionHistoryDTO>> recordProgression(
            @Valid @RequestBody ProgressionCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(careerService.recordProgression(dto)));
    }

    @GetMapping("/progressions/employee/{employeeId}")
    @Operation(summary = "Get employee's progression history")
    public ResponseEntity<ApiResponse<List<ProgressionHistoryDTO>>> getEmployeeHistory(
            @PathVariable UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.success(careerService.getEmployeeHistory(employeeId)));
    }

    // ============ DASHBOARD ============

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR', 'HR_MANAGER')")
    @Operation(summary = "Get career management dashboard")
    public ResponseEntity<ApiResponse<CareerDashboardDTO>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(careerService.getDashboard()));
    }
}
