package com.epm.competency.controller;

import com.epm.common.dto.ApiResponse;
import com.epm.competency.dto.*;
import com.epm.competency.service.OdooImportService;
import com.epm.competency.service.TimesheetAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur API pour l'import et l'analyse Odoo Timesheet
 * Epic 11 - Corrélation Timesheet/Compétences
 * 
 * Endpoints:
 * - POST /api/v1/odoo/import (fichier Excel)
 * - POST /api/v1/odoo/import/api (JSON)
 * - GET /api/v1/odoo/import/{batchId} (statut)
 * - GET /api/v1/odoo/imports (historique)
 * - GET /api/v1/odoo/dashboard (dashboard corrélation)
 * - GET /api/v1/odoo/employees/{id}/metrics (métriques employé)
 * - GET /api/v1/odoo/concentration (analyse HHI)
 * - GET /api/v1/odoo/emerging-skills (compétences émergentes)
 * - POST /api/v1/odoo/export (export analyses)
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/odoo")
@RequiredArgsConstructor
@Tag(name = "Odoo Integration", description = "Import et analyse des données Odoo Timesheet - Epic 11")
public class OdooImportController {

    private final OdooImportService importService;
    private final TimesheetAnalysisService analysisService;

    // ==================== IMPORT ====================

    /**
     * US-TSC-001: Import depuis fichier Excel
     * Format: 18 colonnes harmonisées
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN')")
    @Operation(summary = "Import Excel Odoo", 
               description = "Import batch des données timesheet depuis un fichier Excel (18 colonnes)")
    public ResponseEntity<ApiResponse<ImportResponse>> importFromExcel(
            @Parameter(description = "Fichier Excel (.xlsx)") 
            @RequestPart("file") MultipartFile file,
            Principal principal) {
        
        log.info("Import Excel demandé par {} - Fichier: {}", 
                principal.getName(), file.getOriginalFilename());
        
        // Valider le type de fichier
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".xlsx")) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Format invalide. Seuls les fichiers .xlsx sont acceptés"));
        }
        
        // TODO: Récupérer l'UUID de l'utilisateur depuis le principal
        UUID importedBy = UUID.randomUUID(); // Placeholder
        
        ImportResult result = importService.importFromExcel(file, importedBy);
        ImportResponse response = ImportResponse.from(result);
        
        return ResponseEntity.ok(ApiResponse.success(response, response.getMessage()));
    }

    /**
     * US-TSC-001 - Critère 10: Import via API REST en temps réel
     */
    @PostMapping("/import/api")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN')")
    @Operation(summary = "Import API Odoo", 
               description = "Import en temps réel via API REST (pour intégration ponctuelle)")
    public ResponseEntity<ApiResponse<ImportResponse>> importFromApi(
            @RequestBody ImportApiRequest request,
            Principal principal) {
        
        log.info("Import API demandé par {} - {} entrées", 
                principal.getName(), request.getEntries().size());
        
        UUID importedBy = UUID.randomUUID(); // Placeholder
        
        ImportResult result = importService.importFromApi(request.getEntries(), importedBy);
        ImportResponse response = ImportResponse.from(result);
        
        return ResponseEntity.ok(ApiResponse.success(response, response.getMessage()));
    }

    /**
     * Statut d'un import
     */
    @GetMapping("/import/{batchId}")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN', 'RH')")
    @Operation(summary = "Statut import", description = "Récupérer le statut d'un batch d'import")
    public ResponseEntity<ApiResponse<ImportBatchDTO>> getImportStatus(
            @PathVariable UUID batchId) {
        
        ImportBatchDTO batch = importService.getImportStatus(batchId);
        return ResponseEntity.ok(ApiResponse.success(batch));
    }

    /**
     * Historique des imports
     */
    @GetMapping("/imports")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN', 'RH')")
    @Operation(summary = "Historique imports", description = "Liste des imports récents")
    public ResponseEntity<ApiResponse<List<ImportBatchDTO>>> getRecentImports(
            @RequestParam(defaultValue = "20") int limit) {
        
        List<ImportBatchDTO> imports = importService.getRecentImports(limit);
        return ResponseEntity.ok(ApiResponse.success(imports));
    }

    // ==================== DASHBOARD & ANALYSES ====================

    /**
     * US-TSC-010: Dashboard corrélation temps/compétences
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'DIRECTION')")
    @Operation(summary = "Dashboard corrélation", 
               description = "Vue consolidée de la corrélation timesheet/compétences")
    public ResponseEntity<ApiResponse<TimesheetCorrelationDashboardDTO>> getDashboard(
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID squadId) {
        
        TimesheetCorrelationDashboardDTO dashboard = analysisService.buildDashboard(departmentId, squadId);
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }

    /**
     * US-TSC-005: Analyse des compétences pratiquées
     */
    @GetMapping("/skills/practiced")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'MANAGER')")
    @Operation(summary = "Compétences pratiquées", 
               description = "Liste des compétences pratiquées avec métriques")
    public ResponseEntity<ApiResponse<List<TopPracticedSkillDTO>>> getPracticedSkills(
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(defaultValue = "12") int months,
            @RequestParam(defaultValue = "20") int limit) {
        
        List<TopPracticedSkillDTO> skills = analysisService.getTopPracticedSkills(departmentId, months, limit);
        return ResponseEntity.ok(ApiResponse.success(skills));
    }

    /**
     * US-TSC-006: Consultation temps par collaborateur
     */
    @GetMapping("/employees/{employeeId}/metrics")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'MANAGER') or @securityService.isOwner(#employeeId)")
    @Operation(summary = "Métriques employé", 
               description = "Métriques de compétences pratiquées pour un collaborateur")
    public ResponseEntity<ApiResponse<List<EmployeeSkillMetricDTO>>> getEmployeeMetrics(
            @PathVariable UUID employeeId,
            @RequestParam(defaultValue = "12") int months) {
        
        List<EmployeeSkillMetricDTO> metrics = analysisService.getEmployeeMetrics(employeeId, months);
        return ResponseEntity.ok(ApiResponse.success(metrics));
    }

    /**
     * US-TSC-007: Détection compétences émergentes
     */
    @GetMapping("/emerging-skills")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN')")
    @Operation(summary = "Compétences émergentes", 
               description = "Tags et compétences en croissance rapide")
    public ResponseEntity<ApiResponse<List<EmergingSkillDTO>>> getEmergingSkills(
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(defaultValue = "6") int months,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<EmergingSkillDTO> emerging = analysisService.detectEmergingSkills(departmentId, months, limit);
        return ResponseEntity.ok(ApiResponse.success(emerging));
    }

    /**
     * US-TSC-008: Détection risques de concentration (HHI)
     */
    @GetMapping("/concentration")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'DIRECTION')")
    @Operation(summary = "Analyse concentration HHI", 
               description = "Risques de concentration des compétences (indice Herfindahl-Hirschman)")
    public ResponseEntity<ApiResponse<List<SkillConcentrationDTO>>> getConcentrationRisks(
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(defaultValue = "20") int limit) {
        
        List<SkillConcentrationDTO> risks = analysisService.analyzeConcentration(departmentId, riskLevel, limit);
        return ResponseEntity.ok(ApiResponse.success(risks));
    }

    /**
     * US-TSC-009: Analyse évolution des profils
     */
    @GetMapping("/employees/{employeeId}/evolution")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'MANAGER') or @securityService.isOwner(#employeeId)")
    @Operation(summary = "Évolution profil", 
               description = "Évolution des compétences pratiquées dans le temps")
    public ResponseEntity<ApiResponse<List<EmployeeSkillMetricDTO>>> getProfileEvolution(
            @PathVariable UUID employeeId,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate) {
        
        List<EmployeeSkillMetricDTO> evolution = analysisService.getProfileEvolution(
                employeeId, 
                fromDate != null ? fromDate : LocalDate.now().minusMonths(12),
                toDate != null ? toDate : LocalDate.now());
        return ResponseEntity.ok(ApiResponse.success(evolution));
    }

    /**
     * US-TSC-011: Score de pratique pour intégration au profil
     */
    @GetMapping("/employees/{employeeId}/practice-score")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'MANAGER') or @securityService.isOwner(#employeeId)")
    @Operation(summary = "Score de pratique", 
               description = "Score de pratique pour intégration dans le profil (RG-TSC-03: poids 30%)")
    public ResponseEntity<ApiResponse<Integer>> getPracticeScore(@PathVariable UUID employeeId) {
        
        Integer score = analysisService.calculatePracticeScore(employeeId);
        return ResponseEntity.ok(ApiResponse.success(score, "Score de pratique (poids 30% dans évaluation globale)"));
    }

    /**
     * US-TSC-012: Recommandations formation basées sur temps
     */
    @GetMapping("/employees/{employeeId}/training-recommendations")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'MANAGER') or @securityService.isOwner(#employeeId)")
    @Operation(summary = "Recommandations formation", 
               description = "Suggestions de formations basées sur les compétences pratiquées")
    public ResponseEntity<ApiResponse<List<TrainingRecommendationDTO>>> getTrainingRecommendations(
            @PathVariable UUID employeeId) {
        
        List<TrainingRecommendationDTO> recommendations = analysisService.generateTrainingRecommendations(employeeId);
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }

    // ==================== EXPORT ====================

    /**
     * US-TSC-013: Export analyses corrélation
     */
    @PostMapping("/export")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'DIRECTION')")
    @Operation(summary = "Export analyses", 
               description = "Export des analyses de corrélation (Excel, PDF, CSV)")
    public ResponseEntity<ApiResponse<ExportResponse>> exportAnalyses(@RequestBody ExportRequest request) {
        
        log.info("Export demandé - Format: {}, Scope: {}", request.getFormat(), request.getScope());
        
        ExportResponse response = analysisService.generateExport(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Export généré avec succès"));
    }

    /**
     * Télécharger un export généré
     */
    @GetMapping("/export/{exportId}/download")
    @PreAuthorize("hasAnyRole('RH', 'RH_ADMIN', 'DIRECTION')")
    @Operation(summary = "Télécharger export", description = "Télécharger un fichier d'export généré")
    public ResponseEntity<byte[]> downloadExport(@PathVariable UUID exportId) {
        // TODO: Implémenter le téléchargement depuis le stockage
        return ResponseEntity.ok().build();
    }

    // ==================== CONFIGURATION MAPPING ====================

    /**
     * US-TSC-003: Configuration mapping activity_type → compétences
     */
    @GetMapping("/mappings/activity-types")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN')")
    @Operation(summary = "Liste mappings activity_type")
    public ResponseEntity<ApiResponse<List<ActivityTypeMappingDTO>>> getActivityTypeMappings() {
        List<ActivityTypeMappingDTO> mappings = analysisService.getActivityTypeMappings();
        return ResponseEntity.ok(ApiResponse.success(mappings));
    }

    @PostMapping("/mappings/activity-types")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN')")
    @Operation(summary = "Créer mapping activity_type")
    public ResponseEntity<ApiResponse<ActivityTypeMappingDTO>> createActivityTypeMapping(
            @RequestBody ActivityTypeMappingDTO mapping) {
        ActivityTypeMappingDTO created = analysisService.createActivityTypeMapping(mapping);
        return ResponseEntity.ok(ApiResponse.success(created, "Mapping créé"));
    }

    /**
     * US-TSC-004: Configuration mapping tâches Internal
     */
    @GetMapping("/mappings/internal-patterns")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN')")
    @Operation(summary = "Liste patterns tâches internes", 
               description = "Patterns de détection MENTORING, TRAINER, etc.")
    public ResponseEntity<ApiResponse<List<InternalTaskPatternDTO>>> getInternalPatterns() {
        List<InternalTaskPatternDTO> patterns = analysisService.getInternalPatterns();
        return ResponseEntity.ok(ApiResponse.success(patterns));
    }

    @PostMapping("/mappings/internal-patterns")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN')")
    @Operation(summary = "Créer pattern interne")
    public ResponseEntity<ApiResponse<InternalTaskPatternDTO>> createInternalPattern(
            @RequestBody InternalTaskPatternDTO pattern) {
        InternalTaskPatternDTO created = analysisService.createInternalPattern(pattern);
        return ResponseEntity.ok(ApiResponse.success(created, "Pattern créé"));
    }

    /**
     * Tags non mappés (RG-TS-05)
     */
    @GetMapping("/tags/unmapped")
    @PreAuthorize("hasAnyRole('RH_ADMIN', 'SYSTEM_ADMIN')")
    @Operation(summary = "Tags non mappés", description = "Liste des tags Odoo sans mapping compétence")
    public ResponseEntity<ApiResponse<List<String>>> getUnmappedTags() {
        List<String> unmapped = analysisService.getUnmappedTags();
        return ResponseEntity.ok(ApiResponse.success(unmapped, 
                unmapped.size() + " tags nécessitent un mapping"));
    }
}
