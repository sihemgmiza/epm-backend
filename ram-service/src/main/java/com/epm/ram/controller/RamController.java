package com.epm.ram.controller;

import com.epm.ram.dto.*;
import com.epm.ram.service.RamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ram")
@RequiredArgsConstructor
@Tag(name = "RAM", description = "Risk Assessment Matrix Management")
public class RamController {

    private final RamService ramService;

    // ==================== RAM MATRIX ENDPOINTS ====================

    @PostMapping("/matrices")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Create a new RAM matrix")
    public ResponseEntity<RamMatrixDTO> createMatrix(
            @Valid @RequestBody CreateRamMatrixRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ramService.createMatrix(request));
    }

    @GetMapping("/matrices/{matrixId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get RAM matrix by ID")
    public ResponseEntity<RamMatrixDTO> getMatrix(
            @PathVariable UUID matrixId) {
        return ResponseEntity.ok(ramService.getMatrix(matrixId));
    }

    @PutMapping("/matrices/{matrixId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Update RAM matrix")
    public ResponseEntity<RamMatrixDTO> updateMatrix(
            @PathVariable UUID matrixId,
            @Valid @RequestBody UpdateRamMatrixRequest request) {
        return ResponseEntity.ok(ramService.updateMatrix(matrixId, request));
    }

    @PostMapping("/matrices/{matrixId}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Activate a RAM matrix")
    public ResponseEntity<RamMatrixDTO> activateMatrix(
            @PathVariable UUID matrixId) {
        return ResponseEntity.ok(ramService.activateMatrix(matrixId));
    }

    @PostMapping("/matrices/{matrixId}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Archive a RAM matrix")
    public ResponseEntity<RamMatrixDTO> archiveMatrix(
            @PathVariable UUID matrixId) {
        return ResponseEntity.ok(ramService.archiveMatrix(matrixId));
    }

    @GetMapping("/matrices")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get all RAM matrices with filters")
    public ResponseEntity<Page<RamMatrixDTO>> getMatrices(
            @RequestParam(required = false) UUID organizationId,
            @RequestParam(required = false) UUID departmentId,
            Pageable pageable) {
        return ResponseEntity.ok(ramService.getMatrices(organizationId, departmentId, pageable));
    }

    @GetMapping("/matrices/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get all active RAM matrices")
    public ResponseEntity<List<RamMatrixDTO>> getActiveMatrices() {
        return ResponseEntity.ok(ramService.getActiveMatrices());
    }

    // ==================== COMPETENCY RISK ENDPOINTS ====================

    @PostMapping("/matrices/{matrixId}/risks")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Add competency risk to matrix")
    public ResponseEntity<CompetencyRiskDTO> addCompetencyRisk(
            @PathVariable UUID matrixId,
            @Valid @RequestBody CreateCompetencyRiskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ramService.addCompetencyRisk(matrixId, request));
    }

    @GetMapping("/risks/{riskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get competency risk by ID")
    public ResponseEntity<CompetencyRiskDTO> getCompetencyRisk(
            @PathVariable UUID riskId) {
        return ResponseEntity.ok(ramService.getCompetencyRisk(riskId));
    }

    @PutMapping("/risks/{riskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Update competency risk assessment")
    public ResponseEntity<CompetencyRiskDTO> updateCompetencyRisk(
            @PathVariable UUID riskId,
            @Valid @RequestBody UpdateCompetencyRiskRequest request) {
        return ResponseEntity.ok(ramService.updateCompetencyRisk(riskId, request));
    }

    @DeleteMapping("/risks/{riskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Delete competency risk")
    public ResponseEntity<Void> deleteCompetencyRisk(
            @PathVariable UUID riskId) {
        ramService.deleteCompetencyRisk(riskId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/matrices/{matrixId}/risks")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get all risks in a matrix")
    public ResponseEntity<Page<CompetencyRiskDTO>> getCompetencyRisks(
            @PathVariable UUID matrixId,
            Pageable pageable) {
        return ResponseEntity.ok(ramService.getCompetencyRisks(matrixId, pageable));
    }

    @GetMapping("/matrices/{matrixId}/risks/top")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get top risks by score")
    public ResponseEntity<List<CompetencyRiskDTO>> getTopRisks(
            @PathVariable UUID matrixId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ramService.getTopRisks(matrixId, limit));
    }

    @GetMapping("/matrices/{matrixId}/risks/critical")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get all critical risks in matrix")
    public ResponseEntity<List<CompetencyRiskDTO>> getCriticalRisks(
            @PathVariable UUID matrixId) {
        return ResponseEntity.ok(ramService.getCriticalRisks(matrixId));
    }

    @GetMapping("/risks/critical")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Get all critical risks across all matrices")
    public ResponseEntity<List<CompetencyRiskDTO>> getAllCriticalRisks() {
        return ResponseEntity.ok(ramService.getAllCriticalRisks());
    }

    // ==================== RISK HISTORY ENDPOINTS ====================

    @GetMapping("/risks/{riskId}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get risk assessment history")
    public ResponseEntity<List<RiskHistoryDTO>> getRiskHistory(
            @PathVariable UUID riskId) {
        return ResponseEntity.ok(ramService.getRiskHistory(riskId));
    }

    @GetMapping("/risks/{riskId}/history/range")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get risk history within date range")
    public ResponseEntity<List<RiskHistoryDTO>> getRiskHistoryInRange(
            @PathVariable UUID riskId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ramService.getRiskHistoryInRange(riskId, startDate, endDate));
    }

    // ==================== ALERT ENDPOINTS ====================

    @GetMapping("/alerts/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Get all active alerts")
    public ResponseEntity<List<RiskAlertDTO>> getActiveAlerts(
            @RequestParam(required = false) UUID matrixId) {
        return ResponseEntity.ok(ramService.getActiveAlerts(matrixId));
    }

    @GetMapping("/alerts/urgent")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Get urgent alerts")
    public ResponseEntity<List<RiskAlertDTO>> getUrgentAlerts() {
        return ResponseEntity.ok(ramService.getUrgentAlerts());
    }

    @GetMapping("/alerts/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get alerts assigned to current user")
    public ResponseEntity<List<RiskAlertDTO>> getMyAlerts(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ramService.getAlertsByAssignee(userId));
    }

    @PostMapping("/alerts/{alertId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Acknowledge an alert")
    public ResponseEntity<RiskAlertDTO> acknowledgeAlert(
            @PathVariable UUID alertId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ramService.acknowledgeAlert(alertId, userId));
    }

    @PostMapping("/alerts/{alertId}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Assign alert to a user")
    public ResponseEntity<RiskAlertDTO> assignAlert(
            @PathVariable UUID alertId,
            @RequestParam UUID assignedTo) {
        return ResponseEntity.ok(ramService.assignAlert(alertId, assignedTo));
    }

    @PostMapping("/alerts/{alertId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Resolve an alert")
    public ResponseEntity<RiskAlertDTO> resolveAlert(
            @PathVariable UUID alertId,
            @RequestParam String resolution) {
        return ResponseEntity.ok(ramService.resolveAlert(alertId, resolution));
    }

    @PostMapping("/alerts/{alertId}/escalate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Escalate an alert")
    public ResponseEntity<RiskAlertDTO> escalateAlert(
            @PathVariable UUID alertId,
            @RequestParam UUID escalateTo,
            @RequestParam String reason) {
        return ResponseEntity.ok(ramService.escalateAlert(alertId, escalateTo, reason));
    }

    // ==================== MITIGATION PLAN ENDPOINTS ====================

    @PostMapping("/mitigation-plans")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Create a mitigation plan")
    public ResponseEntity<MitigationPlanDTO> createMitigationPlan(
            @Valid @RequestBody CreateMitigationPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ramService.createMitigationPlan(request));
    }

    @PutMapping("/mitigation-plans/{planId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Update a mitigation plan")
    public ResponseEntity<MitigationPlanDTO> updateMitigationPlan(
            @PathVariable UUID planId,
            @Valid @RequestBody UpdateMitigationPlanRequest request) {
        return ResponseEntity.ok(ramService.updateMitigationPlan(planId, request));
    }

    @PostMapping("/mitigation-plans/{planId}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Start a mitigation plan")
    public ResponseEntity<MitigationPlanDTO> startMitigationPlan(
            @PathVariable UUID planId) {
        return ResponseEntity.ok(ramService.startMitigationPlan(planId));
    }

    @PostMapping("/mitigation-plans/{planId}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Complete a mitigation plan")
    public ResponseEntity<MitigationPlanDTO> completeMitigationPlan(
            @PathVariable UUID planId,
            @RequestParam(required = false) Integer actualRiskReduction) {
        return ResponseEntity.ok(ramService.completeMitigationPlan(planId, actualRiskReduction));
    }

    @GetMapping("/risks/{riskId}/mitigation-plans")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get mitigation plans for a risk")
    public ResponseEntity<List<MitigationPlanDTO>> getMitigationPlans(
            @PathVariable UUID riskId) {
        return ResponseEntity.ok(ramService.getMitigationPlans(riskId));
    }

    @GetMapping("/mitigation-plans/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Get all active mitigation plans")
    public ResponseEntity<List<MitigationPlanDTO>> getActivePlans() {
        return ResponseEntity.ok(ramService.getActivePlans());
    }

    @GetMapping("/mitigation-plans/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Get overdue mitigation plans")
    public ResponseEntity<List<MitigationPlanDTO>> getOverduePlans() {
        return ResponseEntity.ok(ramService.getOverduePlans());
    }

    // ==================== MITIGATION ACTION ENDPOINTS ====================

    @PostMapping("/mitigation-plans/{planId}/actions")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Add action to mitigation plan")
    public ResponseEntity<MitigationActionDTO> addAction(
            @PathVariable UUID planId,
            @Valid @RequestBody CreateMitigationActionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ramService.addAction(planId, request));
    }

    @PutMapping("/actions/{actionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    @Operation(summary = "Update mitigation action")
    public ResponseEntity<MitigationActionDTO> updateAction(
            @PathVariable UUID actionId,
            @Valid @RequestBody UpdateMitigationActionRequest request) {
        return ResponseEntity.ok(ramService.updateAction(actionId, request));
    }

    @GetMapping("/mitigation-plans/{planId}/actions")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get all actions for a plan")
    public ResponseEntity<List<MitigationActionDTO>> getActions(
            @PathVariable UUID planId) {
        return ResponseEntity.ok(ramService.getActions(planId));
    }

    @GetMapping("/actions/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get actions assigned to current user")
    public ResponseEntity<List<MitigationActionDTO>> getMyActions(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ramService.getMyActions(userId));
    }

    // ==================== KEY PERSON LINK ENDPOINTS ====================

    @PostMapping("/risks/{riskId}/key-persons")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Link key person to a risk")
    public ResponseEntity<KeyPersonRiskLinkDTO> linkKeyPerson(
            @PathVariable UUID riskId,
            @Valid @RequestBody CreateKeyPersonLinkRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ramService.linkKeyPerson(riskId, request));
    }

    @GetMapping("/risks/{riskId}/key-persons")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get key persons linked to a risk")
    public ResponseEntity<List<KeyPersonRiskLinkDTO>> getKeyPersonLinks(
            @PathVariable UUID riskId) {
        return ResponseEntity.ok(ramService.getKeyPersonLinks(riskId));
    }

    @GetMapping("/key-persons/without-successors")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    @Operation(summary = "Get key persons without successors (high risk)")
    public ResponseEntity<List<KeyPersonRiskLinkDTO>> getKeyPersonsWithoutSuccessors() {
        return ResponseEntity.ok(ramService.getKeyPersonsWithoutSuccessors());
    }

    // ==================== RISK SCENARIO ENDPOINTS ====================

    @PostMapping("/scenarios")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'ANALYST')")
    @Operation(summary = "Create a risk scenario")
    public ResponseEntity<RiskScenarioDTO> createScenario(
            @Valid @RequestBody CreateRiskScenarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ramService.createScenario(request));
    }

    @PostMapping("/scenarios/{scenarioId}/simulate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'ANALYST')")
    @Operation(summary = "Simulate a risk scenario")
    public ResponseEntity<RiskScenarioDTO> simulateScenario(
            @PathVariable UUID scenarioId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ramService.simulateScenario(scenarioId, userId));
    }

    @GetMapping("/matrices/{matrixId}/scenarios")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get all scenarios for a matrix")
    public ResponseEntity<List<RiskScenarioDTO>> getScenarios(
            @PathVariable UUID matrixId) {
        return ResponseEntity.ok(ramService.getScenarios(matrixId));
    }

    // ==================== DASHBOARD & ANALYTICS ENDPOINTS ====================

    @GetMapping("/matrices/{matrixId}/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER', 'ANALYST')")
    @Operation(summary = "Get RAM dashboard for a matrix")
    public ResponseEntity<RamDashboardDTO> getDashboard(
            @PathVariable UUID matrixId) {
        return ResponseEntity.ok(ramService.getDashboard(matrixId));
    }

    @GetMapping("/matrices/{matrixId}/trends")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'ANALYST')")
    @Operation(summary = "Analyze risk trends over time")
    public ResponseEntity<RiskTrendAnalysisDTO> analyzeTrends(
            @PathVariable UUID matrixId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ramService.analyzeTrends(matrixId, startDate, endDate));
    }
}
