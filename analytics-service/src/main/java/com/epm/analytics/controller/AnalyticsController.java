package com.epm.analytics.controller;

import com.epm.analytics.dto.*;
import com.epm.analytics.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller pour Analytics et Reporting
 * Epic 8 - Reporting & Analytics
 * Port: 8084
 */
@RestController
@RequestMapping("/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics & Reporting", description = "APIs for HR Analytics and Reports - Epic 8")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // ==================== DASHBOARD ENDPOINTS ====================

    @GetMapping("/dashboard")
    @Operation(summary = "Get HR Dashboard", description = "US-RA-001: Global HR dashboard with KPIs")
    public ResponseEntity<HrDashboardResponse> getHrDashboard(
            @RequestParam(required = false) UUID departmentId) {
        return ResponseEntity.ok(analyticsService.getHrDashboard(departmentId));
    }

    // ==================== TRENDS ENDPOINTS ====================

    @GetMapping("/trends/{employeeId}")
    @Operation(summary = "Get Skill Trends", description = "US-RA-011: Skill evaluation trends for employee")
    public ResponseEntity<SkillTrendResponse> getSkillTrends(
            @PathVariable UUID employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) List<UUID> competencyIds) {

        SkillTrendRequest request = SkillTrendRequest.builder()
            .employeeId(employeeId)
            .startDate(startDate)
            .endDate(endDate)
            .category(category)
            .competencyIds(competencyIds)
            .build();

        return ResponseEntity.ok(analyticsService.getSkillTrends(request));
    }

    @PostMapping("/trends/compare")
    @Operation(summary = "Compare Employees", description = "US-RA-015: Compare up to 5 employees (RG-DTE-05)")
    public ResponseEntity<ComparisonResponse> compareEmployees(
            @Valid @RequestBody ComparisonRequest request) {
        return ResponseEntity.ok(analyticsService.compareEmployees(request));
    }

    // ==================== REPORTS ENDPOINTS ====================

    @GetMapping("/competencies/{departmentId}")
    @Operation(summary = "Get Competency Report", description = "US-RA-002: Competency report by department")
    public ResponseEntity<CompetencyReportResponse> getCompetencyReport(
            @PathVariable UUID departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportDate) {
        return ResponseEntity.ok(analyticsService.getCompetencyReport(departmentId, reportDate));
    }

    @GetMapping("/predictive/turnover")
    @Operation(summary = "Get Turnover Prediction", description = "US-RA-008: Predictive turnover analysis")
    public ResponseEntity<TurnoverPredictionResponse> getPredictiveTurnover() {
        return ResponseEntity.ok(analyticsService.getPredictiveTurnover());
    }

    // ==================== EXPORT ENDPOINTS ====================

    @PostMapping("/reports/export")
    @Operation(summary = "Export Report", description = "US-RA-005: Export report in Excel/PDF/CSV")
    public ResponseEntity<byte[]> exportReport(@Valid @RequestBody ReportRequest request) {
        byte[] data = analyticsService.exportReport(request);

        String contentType = switch (request.getFormat().toUpperCase()) {
            case "PDF" -> "application/pdf";
            case "CSV" -> "text/csv";
            default -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        };

        String extension = request.getFormat().toLowerCase();

        return ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=report." + extension)
            .header("Content-Type", contentType)
            .body(data);
    }

    @GetMapping("/reports/{reportId}/status")
    @Operation(summary = "Get Report Status", description = "Check async report generation status")
    public ResponseEntity<ReportResponse> getReportStatus(@PathVariable UUID reportId) {
        return ResponseEntity.ok(analyticsService.getReportStatus(reportId));
    }
}
