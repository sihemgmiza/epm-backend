package com.epm.production.controller;

import com.epm.common.dto.PagedResponse;
import com.epm.common.dto.SuccessResponse;
import com.epm.production.dto.*;
import com.epm.production.service.*;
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
 * REST Controller pour le module Production
 * Epic 18 - Production Monitoring
 * Port: 8092
 */
@RestController
@RequestMapping("/api/v1/production")
@RequiredArgsConstructor
@Tag(name = "Production Monitoring", description = "APIs for CRMA and Production KPIs - Epic 18")
public class ProductionController {

    private final ProductionService productionService;
    private final ValorizationService valorizationService;

    // ==================== CRMA ENDPOINTS ====================

    @PostMapping("/crma/generate")
    @Operation(summary = "Generate CRMA", description = "US-PM-001: Generate monthly activity report")
    public ResponseEntity<SuccessResponse<CrmaResponse>> generateCrma(
            @Valid @RequestBody GenerateCrmaRequest request,
            @RequestHeader("X-User-Id") UUID userId) {

        CrmaResponse response = productionService.generateCrma(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.of(response, "CRMA generated successfully"));
    }

    @GetMapping("/crma/{crmaId}")
    @Operation(summary = "Get CRMA by ID")
    public ResponseEntity<CrmaResponse> getCrma(@PathVariable UUID crmaId) {
        return ResponseEntity.ok(productionService.getCrma(crmaId));
    }

    @GetMapping("/crma")
    @Operation(summary = "List CRMAs", description = "List all CRMAs with pagination")
    public ResponseEntity<PagedResponse<CrmaResponse>> listCrmas(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) UUID departmentId,
            @PageableDefault(size = 12) Pageable pageable) {

        return ResponseEntity.ok(PagedResponse.from(productionService.listCrmas(year, departmentId, pageable)));
    }

    @PostMapping("/crma/{crmaId}/validate")
    @Operation(summary = "Validate CRMA", description = "RG-PM-16: Only DG/PMO can validate")
    public ResponseEntity<CrmaResponse> validateCrma(
            @PathVariable UUID crmaId,
            @RequestHeader("X-User-Id") UUID userId) {

        return ResponseEntity.ok(productionService.validateCrma(crmaId, userId));
    }

    @GetMapping("/crma/{crmaId}/export")
    @Operation(summary = "Export CRMA", description = "US-PM-019: Export to PDF/Excel")
    public ResponseEntity<byte[]> exportCrma(
            @PathVariable UUID crmaId,
            @RequestParam(defaultValue = "pdf") String format) {

        byte[] data = productionService.exportCrma(crmaId, format);
        String contentType = format.equals("pdf") ? "application/pdf" :
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

        return ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=crma." + format)
            .header("Content-Type", contentType)
            .body(data);
    }

    // ==================== KPI ENDPOINTS ====================

    @GetMapping("/kpis/dashboard")
    @Operation(summary = "Get KPI Dashboard", description = "US-PM-005: Productivity KPIs dashboard")
    public ResponseEntity<KpiDashboardResponse> getKpiDashboard(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam(required = false) UUID departmentId) {

        KpiFilterRequest filter = KpiFilterRequest.builder()
            .year(year)
            .month(month)
            .departmentId(departmentId)
            .build();

        return ResponseEntity.ok(productionService.getKpiDashboard(filter));
    }

    @GetMapping("/kpis/trend")
    @Operation(summary = "Get Productivity Trend", description = "US-PM-008: 12-month trend")
    public ResponseEntity<TrendResponse> getProductivityTrend(
            @RequestParam Integer year,
            @RequestParam(defaultValue = "SITE") String scope) {

        return ResponseEntity.ok(productionService.getProductivityTrend(year, scope));
    }

    // ==================== DISPERSION ENDPOINTS ====================

    @GetMapping("/dispersion/stream")
    @Operation(summary = "Get Stream Line Dispersion", description = "US-PM-009: Hours by stream line")
    public ResponseEntity<DispersionResponse> getStreamDispersion(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam(required = false) UUID departmentId) {

        return ResponseEntity.ok(productionService.getStreamDispersion(year, month, departmentId));
    }

    @GetMapping("/dispersion/activity")
    @Operation(summary = "Get Activity Type Dispersion", description = "US-PM-010: Hours by activity type")
    public ResponseEntity<DispersionResponse> getActivityDispersion(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam(required = false) UUID departmentId) {

        return ResponseEntity.ok(productionService.getActivityDispersion(year, month, departmentId));
    }

    // ==================== VALORIZATION ENDPOINTS ====================

    @GetMapping("/valorization")
    @Operation(summary = "Get Valorization", description = "US-PM-012/013: Financial valorization (DG/PMO only)")
    public ResponseEntity<ValorizationResponse> getValorization(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam(required = false) UUID departmentId) {

        return ResponseEntity.ok(productionService.getValorization(year, month, departmentId));
    }

    // ==================== ALERTS ENDPOINTS ====================

    @GetMapping("/alerts")
    @Operation(summary = "Get Production Alerts", description = "Get active alerts for production KPIs")
    public ResponseEntity<PagedResponse<ProductionAlertResponse>> getAlerts(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) Boolean acknowledged,
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(PagedResponse.from(productionService.getAlerts(severity, acknowledged, pageable)));
    }

    @PostMapping("/alerts/{alertId}/acknowledge")
    @Operation(summary = "Acknowledge Alert")
    public ResponseEntity<Void> acknowledgeAlert(
            @PathVariable UUID alertId,
            @RequestHeader("X-User-Id") UUID userId) {

        productionService.acknowledgeAlert(alertId, userId);
        return ResponseEntity.noContent().build();
    }
}
