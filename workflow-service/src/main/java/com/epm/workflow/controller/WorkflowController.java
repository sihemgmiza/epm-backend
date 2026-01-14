package com.epm.workflow.controller;

import com.epm.common.dto.PagedResponse;
import com.epm.common.dto.SuccessResponse;
import com.epm.workflow.dto.*;
import com.epm.workflow.service.WorkflowService;
import com.epm.workflow.service.WorkflowDelegationService;
import com.epm.workflow.service.WorkflowConfigurationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller pour la gestion des workflows
 * Epic 15 - Workflow & Historique Matrices
 * Port: 8088
 */
@RestController
@RequestMapping("/api/v1/workflows")
@RequiredArgsConstructor
@Tag(name = "Workflow Management", description = "APIs for managing validation workflows - Epic 15")
public class WorkflowController {

    private final WorkflowService workflowService;
    private final WorkflowDelegationService delegationService;
    private final WorkflowConfigurationService configurationService;

    // ==================== WORKFLOW INSTANCE ENDPOINTS ====================

    @PostMapping
    @Operation(summary = "Create a new workflow", description = "US-WH-001: Create a 3-level validation workflow")
    public ResponseEntity<SuccessResponse<WorkflowResponse>> createWorkflow(
            @Valid @RequestBody CreateWorkflowRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        
        WorkflowResponse response = workflowService.createWorkflow(
            request, user.getId(), user.getFullName());
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.of(response, "Workflow created successfully"));
    }

    @GetMapping("/{workflowId}")
    @Operation(summary = "Get workflow by ID", description = "Retrieve workflow details including current status and steps")
    public ResponseEntity<WorkflowResponse> getWorkflow(
            @PathVariable UUID workflowId) {
        return ResponseEntity.ok(workflowService.getWorkflow(workflowId));
    }

    @PostMapping("/{workflowId}/actions")
    @Operation(summary = "Execute workflow action", description = "US-WH-001: Execute an action (validate, return, reject, etc.)")
    public ResponseEntity<WorkflowResponse> executeAction(
            @PathVariable UUID workflowId,
            @Valid @RequestBody WorkflowActionRequest request,
            @AuthenticationPrincipal UserPrincipal user,
            HttpServletRequest httpRequest) {
        
        WorkflowResponse response = workflowService.executeAction(
            workflowId, 
            request, 
            user.getId(), 
            user.getFullName(),
            user.getRole(),
            getClientIp(httpRequest),
            httpRequest.getHeader("User-Agent")
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{workflowId}/history")
    @Operation(summary = "Get workflow history", description = "US-WH-004: Get audit trail of all workflow actions")
    public ResponseEntity<List<WorkflowHistoryResponse>> getWorkflowHistory(
            @PathVariable UUID workflowId) {
        return ResponseEntity.ok(workflowService.getWorkflowHistory(workflowId));
    }

    @GetMapping("/pending")
    @Operation(summary = "Get pending workflows for current user", description = "Get workflows awaiting validation")
    public ResponseEntity<PagedResponse<WorkflowResponse>> getPendingWorkflows(
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<WorkflowResponse> page = workflowService.getPendingWorkflowsForValidator(user.getId(), pageable);
        return ResponseEntity.ok(PagedResponse.from(page));
    }

    @GetMapping("/my-workflows")
    @Operation(summary = "Get workflows initiated by current user")
    public ResponseEntity<PagedResponse<WorkflowResponse>> getMyWorkflows(
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<WorkflowResponse> page = workflowService.getWorkflowsByInitiator(user.getId(), pageable);
        return ResponseEntity.ok(PagedResponse.from(page));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get workflow dashboard", description = "US-WH-008: Dashboard with KPIs and pending workflows")
    public ResponseEntity<WorkflowDashboardResponse> getDashboard(
            @RequestParam(required = false) UUID departmentId) {
        return ResponseEntity.ok(workflowService.getDashboard(departmentId));
    }

    // ==================== DELEGATION ENDPOINTS ====================

    @PostMapping("/delegations")
    @Operation(summary = "Create delegation", description = "US-WH-006: Delegate validation power")
    public ResponseEntity<SuccessResponse<DelegationResponse>> createDelegation(
            @Valid @RequestBody CreateDelegationRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        
        DelegationResponse response = delegationService.createDelegation(
            request, user.getId(), user.getFullName());
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.of(response, "Delegation created successfully"));
    }

    @GetMapping("/delegations")
    @Operation(summary = "Get my delegations", description = "Get delegations I've created")
    public ResponseEntity<List<DelegationResponse>> getMyDelegations(
            @AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(delegationService.getDelegationsByDelegator(user.getId()));
    }

    @GetMapping("/delegations/received")
    @Operation(summary = "Get delegations received", description = "Get delegations assigned to me")
    public ResponseEntity<List<DelegationResponse>> getReceivedDelegations(
            @AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(delegationService.getDelegationsForDelegate(user.getId()));
    }

    @DeleteMapping("/delegations/{delegationId}")
    @Operation(summary = "Revoke delegation", description = "US-WH-006: Revoke a delegation before its end date")
    public ResponseEntity<Void> revokeDelegation(
            @PathVariable UUID delegationId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserPrincipal user) {
        
        delegationService.revokeDelegation(delegationId, user.getId(), reason);
        return ResponseEntity.noContent().build();
    }

    // ==================== CONFIGURATION ENDPOINTS ====================

    @GetMapping("/configurations")
    @Operation(summary = "Get workflow configurations", description = "US-WH-002: List all workflow configurations")
    public ResponseEntity<List<ConfigurationResponse>> getConfigurations() {
        return ResponseEntity.ok(configurationService.getAllConfigurations());
    }

    @GetMapping("/configurations/{configId}")
    @Operation(summary = "Get configuration by ID")
    public ResponseEntity<ConfigurationResponse> getConfiguration(
            @PathVariable UUID configId) {
        return ResponseEntity.ok(configurationService.getConfiguration(configId));
    }

    @PostMapping("/configurations")
    @Operation(summary = "Create workflow configuration", description = "US-WH-002: Create new workflow configuration")
    public ResponseEntity<SuccessResponse<ConfigurationResponse>> createConfiguration(
            @Valid @RequestBody CreateConfigurationRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        
        ConfigurationResponse response = configurationService.createConfiguration(request, user.getId());
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.of(response, "Configuration created successfully"));
    }

    @PutMapping("/configurations/{configId}")
    @Operation(summary = "Update workflow configuration", description = "Creates a new version of the configuration")
    public ResponseEntity<ConfigurationResponse> updateConfiguration(
            @PathVariable UUID configId,
            @Valid @RequestBody CreateConfigurationRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        
        return ResponseEntity.ok(configurationService.updateConfiguration(configId, request, user.getId()));
    }

    @PostMapping("/configurations/{configId}/test")
    @Operation(summary = "Test workflow configuration", description = "US-WH-002: Test configuration before activation")
    public ResponseEntity<SuccessResponse<String>> testConfiguration(
            @PathVariable UUID configId,
            @RequestBody TestConfigurationRequest request) {
        
        String result = configurationService.testConfiguration(configId, request);
        return ResponseEntity.ok(SuccessResponse.of(result, "Configuration test completed"));
    }

    // ==================== EXPORT ENDPOINTS ====================

    @GetMapping("/export")
    @Operation(summary = "Export workflow history", description = "US-WH-009: Export workflow history to Excel/PDF/CSV")
    public ResponseEntity<byte[]> exportWorkflowHistory(
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "excel") String format) {
        
        byte[] data = workflowService.exportHistory(departmentId, startDate, endDate, format);
        
        String contentType = switch (format.toLowerCase()) {
            case "pdf" -> "application/pdf";
            case "csv" -> "text/csv";
            default -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        };
        
        return ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=workflow_history." + format)
            .header("Content-Type", contentType)
            .body(data);
    }

    // ==================== HELPER METHODS ====================

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    // ==================== INNER CLASSES ====================

    /**
     * Placeholder for user principal - would be implemented with actual security
     */
    public interface UserPrincipal {
        UUID getId();
        String getFullName();
        String getRole();
    }

    @lombok.Data
    public static class TestConfigurationRequest {
        private UUID entityId;
        private String entityType;
        private java.util.Map<String, Object> testData;
    }
}
