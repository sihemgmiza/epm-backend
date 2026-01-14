package com.epm.interview.controller;

import com.epm.interview.dto.*;
import com.epm.interview.service.InterviewService;
import com.epm.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/interviews")
@RequiredArgsConstructor
@Tag(name = "Interview Management", description = "Interview campaigns, templates, and execution")
public class InterviewController {

    private final InterviewService interviewService;

    // Templates
    @GetMapping("/templates")
    public ResponseEntity<ApiResponse<List<TemplateDTO>>> getAllTemplates() {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getAllTemplates()));
    }

    @GetMapping("/templates/{id}")
    public ResponseEntity<ApiResponse<TemplateDTO>> getTemplateById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getTemplateById(id)));
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    public ResponseEntity<ApiResponse<TemplateDTO>> createTemplate(@Valid @RequestBody TemplateCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(interviewService.createTemplate(dto)));
    }

    @PostMapping("/templates/{templateId}/sections")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    public ResponseEntity<ApiResponse<SectionDTO>> createSection(@PathVariable UUID templateId, @Valid @RequestBody SectionCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(interviewService.createSection(templateId, dto)));
    }

    @PostMapping("/sections/{sectionId}/questions")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR')")
    public ResponseEntity<ApiResponse<QuestionDTO>> createQuestion(@PathVariable UUID sectionId, @Valid @RequestBody QuestionCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(interviewService.createQuestion(sectionId, dto)));
    }

    // Campaigns
    @GetMapping("/campaigns/active")
    public ResponseEntity<ApiResponse<List<CampaignDTO>>> getActiveCampaigns() {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getActiveCampaigns()));
    }

    @GetMapping("/campaigns/{id}")
    public ResponseEntity<ApiResponse<CampaignDTO>> getCampaignById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getCampaignById(id)));
    }

    @PostMapping("/campaigns")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<CampaignDTO>> createCampaign(@Valid @RequestBody CampaignCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(interviewService.createCampaign(dto)));
    }

    @PostMapping("/campaigns/{id}/launch")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<CampaignDTO>> launchCampaign(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.launchCampaign(id)));
    }

    // Interviews
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InterviewDTO>> getInterviewById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getInterviewById(id)));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<Page<InterviewDTO>>> getInterviewsByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            interviewService.getInterviewsByEmployee(employeeId, PageRequest.of(page, size))));
    }

    @GetMapping("/manager/{managerId}/pending")
    public ResponseEntity<ApiResponse<List<InterviewDTO>>> getPendingForManager(@PathVariable UUID managerId) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getPendingInterviewsForManager(managerId)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'MANAGER')")
    public ResponseEntity<ApiResponse<InterviewDTO>> createInterview(@Valid @RequestBody InterviewCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(interviewService.createInterview(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InterviewDTO>> updateInterview(@PathVariable UUID id, @Valid @RequestBody InterviewUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.updateInterview(id, dto)));
    }

    @PostMapping("/{interviewId}/responses")
    public ResponseEntity<ApiResponse<ResponseDTO>> addResponse(@PathVariable UUID interviewId, @Valid @RequestBody ResponseCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(interviewService.addResponse(interviewId, dto)));
    }

    @PostMapping("/{interviewId}/signatures")
    public ResponseEntity<ApiResponse<SignatureDTO>> signInterview(@PathVariable UUID interviewId, @Valid @RequestBody SignatureCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(interviewService.signInterview(interviewId, dto)));
    }

    // Dashboard
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_DIRECTOR', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<InterviewDashboardDTO>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getDashboard()));
    }
}
