package com.epm.pdi.controller;

import com.epm.pdi.dto.*;
import com.epm.pdi.service.PdiService;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pdi")
@RequiredArgsConstructor
@Tag(name = "PDI", description = "Individual Development Plan Management")
public class PdiController {

    private final PdiService pdiService;

    // ========================================
    // DEVELOPMENT PLAN ENDPOINTS
    // ========================================
    
    @GetMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get development plan by ID")
    public ResponseEntity<DevelopmentPlanDTO> getPlanById(@PathVariable UUID id) {
        return ResponseEntity.ok(pdiService.getPlanById(id));
    }
    
    @GetMapping("/plans/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get employee's plan for a specific year")
    public ResponseEntity<DevelopmentPlanDTO> getEmployeePlan(
            @PathVariable UUID employeeId,
            @RequestParam Integer year) {
        return ResponseEntity.ok(pdiService.getEmployeePlan(employeeId, year));
    }
    
    @GetMapping("/plans/employee/{employeeId}/all")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get all development plans for an employee")
    public ResponseEntity<List<DevelopmentPlanDTO>> getEmployeePlans(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(pdiService.getEmployeePlans(employeeId));
    }
    
    @GetMapping("/plans/team/{managerId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get team development plans")
    public ResponseEntity<List<DevelopmentPlanDTO>> getTeamPlans(
            @PathVariable UUID managerId,
            @RequestParam Integer year) {
        return ResponseEntity.ok(pdiService.getTeamPlans(managerId, year));
    }
    
    @PostMapping("/plans")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Create new development plan")
    public ResponseEntity<DevelopmentPlanDTO> createPlan(@Valid @RequestBody DevelopmentPlanCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pdiService.createPlan(dto));
    }
    
    @PutMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Update development plan")
    public ResponseEntity<DevelopmentPlanDTO> updatePlan(
            @PathVariable UUID id,
            @Valid @RequestBody DevelopmentPlanUpdateDTO dto) {
        return ResponseEntity.ok(pdiService.updatePlan(id, dto));
    }
    
    @PostMapping("/plans/{id}/submit")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER')")
    @Operation(summary = "Submit plan for validation")
    public ResponseEntity<DevelopmentPlanDTO> submitPlan(@PathVariable UUID id) {
        return ResponseEntity.ok(pdiService.submitPlan(id));
    }
    
    @PostMapping("/plans/{id}/validate")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Validate or reject plan")
    public ResponseEntity<DevelopmentPlanDTO> validatePlan(
            @PathVariable UUID id,
            @RequestParam UUID validatorId,
            @RequestParam boolean approved,
            @RequestParam(required = false) String comment) {
        return ResponseEntity.ok(pdiService.validatePlan(id, validatorId, approved, comment));
    }
    
    @PostMapping("/plans/{id}/start")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Start development plan")
    public ResponseEntity<DevelopmentPlanDTO> startPlan(@PathVariable UUID id) {
        return ResponseEntity.ok(pdiService.startPlan(id));
    }

    // ========================================
    // DEVELOPMENT ACTION ENDPOINTS
    // ========================================
    
    @PostMapping("/plans/{planId}/actions")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Add action to plan")
    public ResponseEntity<DevelopmentActionDTO> createAction(
            @PathVariable UUID planId,
            @Valid @RequestBody DevelopmentActionCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pdiService.createAction(planId, dto));
    }
    
    @PostMapping("/actions/{actionId}/progress")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Update action progress")
    public ResponseEntity<DevelopmentActionDTO> updateActionProgress(
            @PathVariable UUID actionId,
            @Valid @RequestBody ActionProgressUpdateDTO dto) {
        return ResponseEntity.ok(pdiService.updateActionProgress(actionId, dto));
    }
    
    @PostMapping("/actions/{actionId}/validate")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Validate completed action")
    public ResponseEntity<DevelopmentActionDTO> validateAction(
            @PathVariable UUID actionId,
            @RequestParam UUID validatorId) {
        return ResponseEntity.ok(pdiService.validateAction(actionId, validatorId));
    }

    // ========================================
    // DEVELOPMENT OBJECTIVE ENDPOINTS
    // ========================================
    
    @PostMapping("/plans/{planId}/objectives")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Add objective to plan")
    public ResponseEntity<DevelopmentObjectiveDTO> createObjective(
            @PathVariable UUID planId,
            @Valid @RequestBody DevelopmentObjectiveCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pdiService.createObjective(planId, dto));
    }
    
    @PostMapping("/objectives/{objectiveId}/achieve")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Mark objective as achieved")
    public ResponseEntity<DevelopmentObjectiveDTO> markObjectiveAchieved(@PathVariable UUID objectiveId) {
        return ResponseEntity.ok(pdiService.markObjectiveAchieved(objectiveId));
    }

    // ========================================
    // TRAINING CATALOG ENDPOINTS
    // ========================================
    
    @GetMapping("/trainings")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get training catalog")
    public ResponseEntity<Page<TrainingDTO>> getTrainings(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(pdiService.getTrainings(pageable));
    }
    
    @GetMapping("/trainings/search")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Search trainings")
    public ResponseEntity<List<TrainingDTO>> searchTrainings(@RequestParam String keyword) {
        return ResponseEntity.ok(pdiService.searchTrainings(keyword));
    }
    
    @PostMapping("/trainings")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Create training in catalog")
    public ResponseEntity<TrainingDTO> createTraining(@Valid @RequestBody TrainingCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pdiService.createTraining(dto));
    }

    // ========================================
    // TRAINING SESSION ENDPOINTS
    // ========================================
    
    @GetMapping("/sessions/upcoming")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get upcoming training sessions")
    public ResponseEntity<List<TrainingSessionDTO>> getUpcomingSessions(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now();
        LocalDate end = endDate != null ? endDate : LocalDate.now().plusMonths(3);
        return ResponseEntity.ok(pdiService.getUpcomingSessions(start, end));
    }
    
    @PostMapping("/sessions")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Create training session")
    public ResponseEntity<TrainingSessionDTO> createSession(@Valid @RequestBody TrainingSessionCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pdiService.createSession(dto));
    }
    
    @PostMapping("/sessions/{sessionId}/open")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Open session for registration")
    public ResponseEntity<TrainingSessionDTO> openSessionRegistration(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(pdiService.openSessionRegistration(sessionId));
    }

    // ========================================
    // REGISTRATION ENDPOINTS
    // ========================================
    
    @PostMapping("/registrations")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Register for training session")
    public ResponseEntity<TrainingRegistrationDTO> registerForTraining(
            @Valid @RequestBody RegistrationRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pdiService.registerForTraining(dto));
    }
    
    @PostMapping("/registrations/{registrationId}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Approve registration")
    public ResponseEntity<TrainingRegistrationDTO> approveRegistration(
            @PathVariable UUID registrationId,
            @RequestParam UUID approverId) {
        return ResponseEntity.ok(pdiService.approveRegistration(registrationId, approverId));
    }
    
    @PostMapping("/registrations/{registrationId}/attendance")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Record attendance")
    public ResponseEntity<TrainingRegistrationDTO> recordAttendance(
            @PathVariable UUID registrationId,
            @RequestParam boolean attended,
            @RequestParam(required = false) Integer completionScore) {
        return ResponseEntity.ok(pdiService.recordAttendance(registrationId, attended, completionScore));
    }
    
    @PostMapping("/registrations/{registrationId}/feedback")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Submit training feedback")
    public ResponseEntity<TrainingRegistrationDTO> submitFeedback(
            @PathVariable UUID registrationId,
            @Valid @RequestBody RegistrationFeedbackDTO dto) {
        return ResponseEntity.ok(pdiService.submitFeedback(registrationId, dto));
    }

    // ========================================
    // DASHBOARD ENDPOINTS
    // ========================================
    
    @GetMapping("/dashboard/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get employee PDI dashboard")
    public ResponseEntity<PdiDashboardDTO> getEmployeeDashboard(
            @PathVariable UUID employeeId,
            @RequestParam Integer year) {
        return ResponseEntity.ok(pdiService.getEmployeeDashboard(employeeId, year));
    }
    
    @GetMapping("/dashboard/team/{managerId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR', 'ADMIN')")
    @Operation(summary = "Get team PDI dashboard")
    public ResponseEntity<TeamPdiDashboardDTO> getTeamDashboard(
            @PathVariable UUID managerId,
            @RequestParam Integer year) {
        return ResponseEntity.ok(pdiService.getTeamDashboard(managerId, year));
    }
}
