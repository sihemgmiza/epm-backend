package com.epm.evaluation.controller;

import com.epm.common.dto.PagedResponse;
import com.epm.common.dto.SuccessResponse;
import com.epm.evaluation.dto.*;
import com.epm.evaluation.service.EvaluationService;
import com.epm.evaluation.service.EvaluationExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller pour l'évaluation individuelle des compétences
 * Epic 16 - Évaluation Matrice Individuelle
 * Port: 8090
 */
@RestController
@RequestMapping("/api/v1/individual-evaluations")
@RequiredArgsConstructor
@Tag(name = "Individual Evaluation", description = "APIs for individual competency evaluation - Epic 16")
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final EvaluationExportService exportService;

    // ==================== EVALUATION LIFECYCLE ====================

    @PostMapping
    @Operation(summary = "Initiate a new evaluation", 
               description = "US-EMI-001: Manager initiates bipartite evaluation workflow")
    public ResponseEntity<SuccessResponse<EvaluationResponse>> initiateEvaluation(
            @Valid @RequestBody InitiateEvaluationRequest request,
            @RequestHeader("X-User-Id") UUID managerId,
            @RequestHeader("X-User-Name") String managerName) {
        
        EvaluationResponse response = evaluationService.initiateEvaluation(request, managerId, managerName);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.of(response, "Evaluation initiated successfully"));
    }

    @GetMapping("/{evaluationId}")
    @Operation(summary = "Get evaluation by ID", description = "Retrieve evaluation details")
    public ResponseEntity<EvaluationResponse> getEvaluation(@PathVariable UUID evaluationId) {
        return ResponseEntity.ok(evaluationService.getEvaluation(evaluationId));
    }

    @PutMapping("/{evaluationId}/self-eval")
    @Operation(summary = "Submit self-evaluation", 
               description = "US-EMI-002: Employee submits self-evaluation of competencies")
    public ResponseEntity<EvaluationResponse> submitSelfEvaluation(
            @PathVariable UUID evaluationId,
            @Valid @RequestBody SubmitSelfEvalRequest request,
            @RequestHeader("X-User-Id") UUID employeeId) {
        
        return ResponseEntity.ok(evaluationService.submitSelfEvaluation(evaluationId, request, employeeId));
    }

    @PutMapping("/{evaluationId}/mgr-eval")
    @Operation(summary = "Submit manager evaluation", 
               description = "US-EMI-003: Manager submits evaluation of employee competencies")
    public ResponseEntity<EvaluationResponse> submitManagerEvaluation(
            @PathVariable UUID evaluationId,
            @Valid @RequestBody SubmitManagerEvalRequest request,
            @RequestHeader("X-User-Id") UUID managerId) {
        
        return ResponseEntity.ok(evaluationService.submitManagerEvaluation(evaluationId, request, managerId));
    }

    @GetMapping("/{evaluationId}/comparison")
    @Operation(summary = "Get comparison view", 
               description = "US-EMI-004: View side-by-side comparison of self and manager evaluations")
    public ResponseEntity<ComparisonViewResponse> getComparisonView(@PathVariable UUID evaluationId) {
        return ResponseEntity.ok(evaluationService.getComparisonView(evaluationId));
    }

    @PutMapping("/{evaluationId}/validate")
    @Operation(summary = "Consolidate and validate evaluation", 
               description = "US-EMI-005: Manager consolidates and validates final levels")
    public ResponseEntity<EvaluationResponse> consolidateAndValidate(
            @PathVariable UUID evaluationId,
            @Valid @RequestBody ConsolidateEvaluationRequest request,
            @RequestHeader("X-User-Id") UUID managerId) {
        
        return ResponseEntity.ok(evaluationService.consolidateAndValidate(evaluationId, request, managerId));
    }

    // ==================== HISTORY ====================

    @GetMapping("/employees/{employeeId}/evaluation-history")
    @Operation(summary = "Get employee evaluation history", 
               description = "US-EMI-006: View history of all validated evaluations for an employee")
    public ResponseEntity<EvaluationHistoryResponse> getEmployeeHistory(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(evaluationService.getEmployeeHistory(employeeId));
    }

    // ==================== LISTS ====================

    @GetMapping("/pending/self-eval")
    @Operation(summary = "Get my pending self-evaluations", 
               description = "List evaluations awaiting employee's self-evaluation")
    public ResponseEntity<PagedResponse<EvaluationResponse>> getPendingSelfEvaluations(
            @RequestHeader("X-User-Id") UUID employeeId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        return ResponseEntity.ok(PagedResponse.from(
            evaluationService.getPendingSelfEvaluationsForEmployee(employeeId, pageable)));
    }

    @GetMapping("/pending/mgr-eval")
    @Operation(summary = "Get pending manager evaluations", 
               description = "List evaluations awaiting manager's evaluation")
    public ResponseEntity<PagedResponse<EvaluationResponse>> getPendingManagerEvaluations(
            @RequestHeader("X-User-Id") UUID managerId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        return ResponseEntity.ok(PagedResponse.from(
            evaluationService.getPendingManagerEvaluationsFor(managerId, pageable)));
    }

    // ==================== ALERTS ====================

    @GetMapping("/alerts")
    @Operation(summary = "Get evaluation alerts dashboard", 
               description = "US-EMI-007: View alerts for significant gaps (> 2 levels)")
    public ResponseEntity<AlertDashboardResponse> getAlertsDashboard(
            @RequestParam(required = false) UUID departmentId) {
        
        return ResponseEntity.ok(evaluationService.getAlertsDashboard(departmentId));
    }

    @PutMapping("/alerts/{alertId}/acknowledge")
    @Operation(summary = "Acknowledge an alert", description = "HRBP acknowledges and takes ownership of alert")
    public ResponseEntity<AlertResponse> acknowledgeAlert(
            @PathVariable UUID alertId,
            @RequestHeader("X-User-Id") UUID hrbpId,
            @RequestHeader("X-User-Name") String hrbpName) {
        
        return ResponseEntity.ok(evaluationService.acknowledgeAlert(alertId, hrbpId, hrbpName));
    }

    @PutMapping("/alerts/{alertId}/resolve")
    @Operation(summary = "Resolve an alert", description = "HRBP resolves the alert with a comment")
    public ResponseEntity<AlertResponse> resolveAlert(
            @PathVariable UUID alertId,
            @Valid @RequestBody ResolveAlertRequest request,
            @RequestHeader("X-User-Id") UUID hrbpId) {
        
        return ResponseEntity.ok(evaluationService.resolveAlert(alertId, request, hrbpId));
    }

    // ==================== EXPORT ====================

    @GetMapping("/{evaluationId}/export")
    @Operation(summary = "Export evaluation", 
               description = "US-EMI-008: Export evaluation report as PDF or Excel")
    public ResponseEntity<byte[]> exportEvaluation(
            @PathVariable UUID evaluationId,
            @RequestParam(defaultValue = "pdf") String format) {
        
        byte[] data = exportService.exportEvaluation(evaluationId, format);
        
        String contentType = format.equalsIgnoreCase("pdf") ? 
            MediaType.APPLICATION_PDF_VALUE : 
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        
        String filename = "evaluation_" + evaluationId + "." + format;
        
        return ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=" + filename)
            .header("Content-Type", contentType)
            .body(data);
    }
}
