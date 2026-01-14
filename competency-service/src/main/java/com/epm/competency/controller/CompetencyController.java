package com.epm.competency.controller;

import com.epm.common.dto.ApiResponse;
import com.epm.common.dto.PageDTO;
import com.epm.competency.dto.*;
import com.epm.competency.service.CompetencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Competency Management", description = "APIs for managing competency reference data")
public class CompetencyController {
    
    private final CompetencyService competencyService;
    
    // ============= Categories =============
    
    @GetMapping("/categories")
    @Operation(summary = "Get all competency categories")
    public ResponseEntity<ApiResponse<List<CompetencyCategoryDTO>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getAllCategories()));
    }
    
    @GetMapping("/categories/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<CompetencyCategoryDTO>> getCategoryById(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getCategoryById(id)));
    }
    
    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Create a new category")
    public ResponseEntity<ApiResponse<CompetencyCategoryDTO>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(competencyService.createCategory(request)));
    }
    
    @PutMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Update a category")
    public ResponseEntity<ApiResponse<CompetencyCategoryDTO>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CreateCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.updateCategory(id, request)));
    }
    
    // ============= Domains =============

    @GetMapping("/competency-domains")
    @Operation(summary = "Get all competency domains")
    public ResponseEntity<ApiResponse<List<CompetencyDomainDTO>>> getAllDomains() {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getAllDomains()));
    }

    @GetMapping("/categories/{categoryId}/domains")
    @Operation(summary = "Get domains by category")
    public ResponseEntity<ApiResponse<List<CompetencyDomainDTO>>> getDomainsByCategory(
            @PathVariable UUID categoryId) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getDomainsByCategory(categoryId)));
    }
    
    @GetMapping("/domains/{id}")
    @Operation(summary = "Get domain by ID")
    public ResponseEntity<ApiResponse<CompetencyDomainDTO>> getDomainById(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getDomainById(id)));
    }
    
    @PostMapping("/domains")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Create a new domain")
    public ResponseEntity<ApiResponse<CompetencyDomainDTO>> createDomain(
            @Valid @RequestBody CreateDomainRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(competencyService.createDomain(request)));
    }
    
    // ============= Competencies =============
    
    @GetMapping("/competencies/{id}")
    @Operation(summary = "Get competency by ID")
    public ResponseEntity<ApiResponse<CompetencyDetailDTO>> getCompetencyById(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getCompetencyById(id)));
    }
    
    @GetMapping("/competencies")
    @Operation(summary = "Search competencies with filters")
    public ResponseEntity<ApiResponse<PageDTO<CompetencyDetailDTO>>> searchCompetencies(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID domainId,
            @RequestParam(required = false) Boolean criticalOnly,
            @RequestParam(defaultValue = "true") Boolean activeOnly,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        CompetencySearchRequest request = CompetencySearchRequest.builder()
                .query(query)
                .categoryId(categoryId)
                .domainId(domainId)
                .criticalOnly(criticalOnly)
                .activeOnly(activeOnly)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(competencyService.searchCompetencies(request)));
    }
    
    @PostMapping("/competencies")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Create a new competency")
    public ResponseEntity<ApiResponse<CompetencyDetailDTO>> createCompetency(
            @Valid @RequestBody CreateCompetencyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(competencyService.createCompetency(request)));
    }
    
    @PutMapping("/competencies/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Update a competency")
    public ResponseEntity<ApiResponse<CompetencyDetailDTO>> updateCompetency(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCompetencyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.updateCompetency(id, request)));
    }
    
    @DeleteMapping("/competencies/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Soft delete a competency")
    public ResponseEntity<Void> deleteCompetency(@PathVariable UUID id) {
        competencyService.deleteCompetency(id);
        return ResponseEntity.noContent().build();
    }
    
    // ============= Competency Tree =============
    
    @GetMapping("/competencies/tree")
    @Operation(summary = "Get full competency tree structure")
    public ResponseEntity<ApiResponse<CompetencyTreeDTO>> getCompetencyTree() {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getCompetencyTree()));
    }
    
    // ============= HHI Analysis =============
    
    @GetMapping("/competencies/{id}/hhi")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN', 'HRBP', 'DIRECTION')")
    @Operation(summary = "Calculate HHI concentration index for a competency")
    public ResponseEntity<ApiResponse<HHIAnalysisDTO>> calculateHHI(
            @PathVariable UUID id,
            @RequestParam(required = false) @Parameter(description = "Analysis start date (default: 12 months ago)") LocalDate fromDate) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.calculateHHI(id, fromDate)));
    }
    
    @PostMapping("/competencies/hhi/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN', 'HRBP', 'DIRECTION')")
    @Operation(summary = "Run batch HHI analysis on multiple competencies")
    public ResponseEntity<ApiResponse<List<HHIAnalysisDTO>>> batchHHIAnalysis(
            @Valid @RequestBody HHIBatchAnalysisRequest request) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.batchHHIAnalysis(request)));
    }
    
    // ============= Tag Mappings =============
    
    @GetMapping("/competencies/{competencyId}/tag-mappings")
    @Operation(summary = "Get Odoo tag mappings for a competency")
    public ResponseEntity<ApiResponse<List<TagMappingDTO>>> getMappingsByCompetency(
            @PathVariable UUID competencyId) {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getMappingsByCompetency(competencyId)));
    }
    
    @GetMapping("/tag-mappings/unvalidated")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Get unvalidated tag mappings")
    public ResponseEntity<ApiResponse<List<TagMappingDTO>>> getUnvalidatedMappings() {
        return ResponseEntity.ok(ApiResponse.success(competencyService.getUnvalidatedMappings()));
    }
    
    @PostMapping("/tag-mappings")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Create a new tag mapping")
    public ResponseEntity<ApiResponse<TagMappingDTO>> createTagMapping(
            @Valid @RequestBody CreateTagMappingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(competencyService.createTagMapping(request)));
    }
    
    @PostMapping("/tag-mappings/{id}/validate")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH_ADMIN')")
    @Operation(summary = "Validate a tag mapping")
    public ResponseEntity<ApiResponse<TagMappingDTO>> validateTagMapping(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID newCompetencyId) {
        // TODO: Get validator ID from security context
        UUID validatorId = UUID.randomUUID();
        return ResponseEntity.ok(ApiResponse.success(
                competencyService.validateMapping(id, validatorId, newCompetencyId)));
    }
}
