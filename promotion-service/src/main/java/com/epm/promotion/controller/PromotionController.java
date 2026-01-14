package com.epm.promotion.controller;

import com.epm.common.dto.PagedResponse;
import com.epm.common.dto.SuccessResponse;
import com.epm.promotion.dto.*;
import com.epm.promotion.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller pour la gestion des promotions step ladder
 * Epic 17 - Promotion Step Ladder
 * Port: 8091
 */
@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
@Tag(name = "Promotion Management", description = "APIs for step ladder promotions - Epic 17")
public class PromotionController {

    private final PromotionService promotionService;

    // ==================== PROMOTION LIFECYCLE ====================

    @PostMapping
    @Operation(summary = "Propose a promotion", 
               description = "US-PSL-001: Manager proposes promotion to a target step during evaluation")
    public ResponseEntity<SuccessResponse<PromotionResponse>> proposePromotion(
            @Valid @RequestBody ProposePromotionRequest request,
            @RequestHeader("X-User-Id") UUID proposedBy,
            @RequestHeader("X-User-Name") String proposedByName) {
        
        PromotionResponse response = promotionService.proposePromotion(request, proposedBy, proposedByName);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.of(response, "Promotion proposed successfully"));
    }

    @GetMapping("/{promotionId}")
    @Operation(summary = "Get promotion by ID", description = "Retrieve promotion details including gaps and objectives")
    public ResponseEntity<PromotionResponse> getPromotion(@PathVariable UUID promotionId) {
        return ResponseEntity.ok(promotionService.getPromotion(promotionId));
    }

    @GetMapping("/{promotionId}/gaps")
    @Operation(summary = "Get promotion gaps detail",
               description = "US-PSL-004: Get detailed gap analysis for the promotion")
    public ResponseEntity<java.util.List<GapDetailResponse>> getPromotionGaps(@PathVariable UUID promotionId) {
        return ResponseEntity.ok(promotionService.getPromotionGaps(promotionId));
    }

    @PutMapping("/{promotionId}/validate")
    @Operation(summary = "Validate promotion", 
               description = "US-PSL-005: Validate promotion and auto-generate SMART objectives")
    public ResponseEntity<PromotionResponse> validatePromotion(
            @PathVariable UUID promotionId,
            @Valid @RequestBody ValidatePromotionRequest request,
            @RequestHeader("X-User-Id") UUID validatedBy) {
        
        return ResponseEntity.ok(promotionService.validatePromotion(promotionId, request, validatedBy));
    }

    @PutMapping("/{promotionId}/start")
    @Operation(summary = "Start promotion progress", description = "Move promotion to IN_PROGRESS status")
    public ResponseEntity<PromotionResponse> startProgress(@PathVariable UUID promotionId) {
        return ResponseEntity.ok(promotionService.startProgress(promotionId));
    }

    // ==================== COMPARATIVE VIEW ====================

    @GetMapping("/compare")
    @Operation(summary = "Get comparative view", 
               description = "US-PSL-002/003: Compare current step vs target step competencies")
    public ResponseEntity<ComparativeViewResponse> getComparativeView(
            @RequestParam UUID employeeId,
            @RequestParam UUID targetStepId) {
        
        return ResponseEntity.ok(promotionService.getComparativeView(employeeId, targetStepId));
    }

    // ==================== OBJECTIVES ====================

    @PutMapping("/{promotionId}/objectives/{objectiveId}")
    @Operation(summary = "Update objective", description = "Update progress or details of a promotion objective")
    public ResponseEntity<PromotionResponse> updateObjective(
            @PathVariable UUID promotionId,
            @PathVariable UUID objectiveId,
            @Valid @RequestBody UpdateObjectiveRequest request) {
        
        return ResponseEntity.ok(promotionService.updateObjective(promotionId, objectiveId, request));
    }

    @PutMapping("/{promotionId}/objectives/{objectiveId}/complete")
    @Operation(summary = "Mark objective as achieved", 
               description = "Manager marks an objective as achieved with final level")
    public ResponseEntity<PromotionResponse> completeObjective(
            @PathVariable UUID promotionId,
            @PathVariable UUID objectiveId,
            @Valid @RequestBody CompleteObjectiveRequest request,
            @RequestHeader("X-User-Id") UUID managerId) {
        
        return ResponseEntity.ok(promotionService.completeObjective(
            promotionId, objectiveId, request, managerId));
    }

    // ==================== HISTORY & DASHBOARD ====================

    @GetMapping("/employees/{employeeId}/history")
    @Operation(summary = "Get employee promotion history", 
               description = "US-PSL-007: View all promotions for an employee")
    public ResponseEntity<PromotionHistoryResponse> getEmployeeHistory(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(promotionService.getEmployeeHistory(employeeId));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get promotions dashboard", 
               description = "US-PSL-008: Dashboard with promotion statistics and KPIs")
    public ResponseEntity<PromotionDashboardResponse> getDashboard() {
        return ResponseEntity.ok(promotionService.getDashboard());
    }

    @GetMapping("/active")
    @Operation(summary = "Get active promotions", description = "List all validated and in-progress promotions")
    public ResponseEntity<PagedResponse<PromotionResponse>> getActivePromotions(
            @PageableDefault(size = 20) Pageable pageable) {
        
        return ResponseEntity.ok(PagedResponse.from(
            promotionService.getActivePromotions(pageable)));
    }

    // ==================== SIMULATION ====================

    @PostMapping("/simulate")
    @Operation(summary = "Simulate promotion (what-if)", 
               description = "US-PSL-009: Simulate promotion without saving, with optional virtual skill levels")
    public ResponseEntity<SimulationResponse> simulatePromotion(
            @Valid @RequestBody SimulatePromotionRequest request) {
        
        return ResponseEntity.ok(promotionService.simulatePromotion(request));
    }
}
