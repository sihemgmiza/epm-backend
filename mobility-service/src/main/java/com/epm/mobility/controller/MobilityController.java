package com.epm.mobility.controller;

import com.epm.mobility.dto.*;
import com.epm.mobility.service.MobilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mobility")
@RequiredArgsConstructor
@Tag(name = "Mobility", description = "Internal mobility and job posting management")
public class MobilityController {

    private final MobilityService mobilityService;

    // ==================== JOB POSTINGS ====================

    @PostMapping("/postings")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Create a new job posting")
    public ResponseEntity<JobPostingDTO> createJobPosting(@Valid @RequestBody CreateJobPostingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mobilityService.createJobPosting(request));
    }

    @PutMapping("/postings/{postingId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Update a job posting")
    public ResponseEntity<JobPostingDTO> updateJobPosting(
            @PathVariable UUID postingId,
            @Valid @RequestBody UpdateJobPostingRequest request) {
        return ResponseEntity.ok(mobilityService.updateJobPosting(postingId, request));
    }

    @PostMapping("/postings/{postingId}/publish")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Publish a job posting")
    public ResponseEntity<JobPostingDTO> publishPosting(@PathVariable UUID postingId) {
        return ResponseEntity.ok(mobilityService.publishPosting(postingId));
    }

    @PostMapping("/postings/{postingId}/close")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Close a job posting")
    public ResponseEntity<JobPostingDTO> closePosting(
            @PathVariable UUID postingId,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(mobilityService.closePosting(postingId, reason));
    }

    @PostMapping("/postings/{postingId}/fill")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Mark a posting as filled")
    public ResponseEntity<JobPostingDTO> fillPosting(@PathVariable UUID postingId) {
        return ResponseEntity.ok(mobilityService.fillPosting(postingId));
    }

    @GetMapping("/postings/{postingId}")
    @Operation(summary = "Get a job posting by ID")
    public ResponseEntity<JobPostingDTO> getJobPosting(@PathVariable UUID postingId) {
        return ResponseEntity.ok(mobilityService.getJobPosting(postingId));
    }

    @GetMapping("/postings/active")
    @Operation(summary = "Get all active (published) job postings")
    public ResponseEntity<Page<JobPostingDTO>> getActivePostings(Pageable pageable) {
        return ResponseEntity.ok(mobilityService.getActivePostings(pageable));
    }

    @PostMapping("/postings/search")
    @Operation(summary = "Search job postings with filters")
    public ResponseEntity<Page<JobPostingDTO>> searchPostings(
            @RequestBody JobPostingSearchRequest request,
            Pageable pageable) {
        return ResponseEntity.ok(mobilityService.searchPostings(request, pageable));
    }

    @GetMapping("/postings/manager/{managerId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN') or @securityService.isCurrentUser(#managerId)")
    @Operation(summary = "Get postings by hiring manager")
    public ResponseEntity<List<JobPostingDTO>> getPostingsByHiringManager(@PathVariable UUID managerId) {
        return ResponseEntity.ok(mobilityService.getPostingsByHiringManager(managerId));
    }

    // ==================== APPLICATIONS ====================

    @PostMapping("/applications")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Submit a job application")
    public ResponseEntity<ApplicationDTO> submitApplication(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SubmitApplicationRequest request) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mobilityService.submitApplication(employeeId, request));
    }

    @PutMapping("/applications/{applicationId}/status")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Update application status")
    public ResponseEntity<ApplicationDTO> updateApplicationStatus(
            @PathVariable UUID applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID updatedBy = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.updateApplicationStatus(applicationId, request, updatedBy));
    }

    @PostMapping("/applications/{applicationId}/manager-approval")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Manager approval for employee's application")
    public ResponseEntity<ApplicationDTO> approveByManager(
            @PathVariable UUID applicationId,
            @RequestParam boolean approved,
            @RequestParam(required = false) String comment,
            @AuthenticationPrincipal Jwt jwt) {
        UUID managerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.approveByManager(applicationId, managerId, approved, comment));
    }

    @GetMapping("/applications/{applicationId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN') or @securityService.isApplicationOwner(#applicationId)")
    @Operation(summary = "Get application by ID")
    public ResponseEntity<ApplicationDTO> getApplication(@PathVariable UUID applicationId) {
        return ResponseEntity.ok(mobilityService.getApplication(applicationId));
    }

    @GetMapping("/applications/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN') or @securityService.isCurrentUser(#employeeId)")
    @Operation(summary = "Get all applications by employee")
    public ResponseEntity<List<ApplicationDTO>> getEmployeeApplications(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(mobilityService.getEmployeeApplications(employeeId));
    }

    @GetMapping("/applications/posting/{postingId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get all applications for a posting")
    public ResponseEntity<Page<ApplicationDTO>> getPostingApplications(
            @PathVariable UUID postingId,
            Pageable pageable) {
        return ResponseEntity.ok(mobilityService.getPostingApplications(postingId, pageable));
    }

    @GetMapping("/applications/pending-approvals")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get applications pending manager approval")
    public ResponseEntity<List<ApplicationDTO>> getPendingManagerApprovals(@AuthenticationPrincipal Jwt jwt) {
        UUID managerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.getPendingManagerApprovals(managerId));
    }

    @PostMapping("/applications/{applicationId}/withdraw")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Withdraw an application")
    public ResponseEntity<ApplicationDTO> withdrawApplication(
            @PathVariable UUID applicationId,
            @RequestParam String reason,
            @AuthenticationPrincipal Jwt jwt) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.withdrawApplication(applicationId, employeeId, reason));
    }

    // ==================== MOBILITY WISHES ====================

    @PostMapping("/wishes")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Create a mobility wish")
    public ResponseEntity<MobilityWishDTO> createMobilityWish(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateMobilityWishRequest request) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mobilityService.createMobilityWish(employeeId, request));
    }

    @PutMapping("/wishes/{wishId}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Update a mobility wish")
    public ResponseEntity<MobilityWishDTO> updateMobilityWish(
            @PathVariable UUID wishId,
            @Valid @RequestBody UpdateMobilityWishRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.updateMobilityWish(wishId, employeeId, request));
    }

    @GetMapping("/wishes/active")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get active mobility wish for current employee")
    public ResponseEntity<MobilityWishDTO> getActiveMobilityWish(@AuthenticationPrincipal Jwt jwt) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        MobilityWishDTO wish = mobilityService.getActiveMobilityWish(employeeId);
        return wish != null ? ResponseEntity.ok(wish) : ResponseEntity.noContent().build();
    }

    @GetMapping("/wishes/team")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get mobility wishes for team members")
    public ResponseEntity<List<MobilityWishDTO>> getTeamMobilityWishes(@AuthenticationPrincipal Jwt jwt) {
        UUID managerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.getTeamMobilityWishes(managerId));
    }

    @DeleteMapping("/wishes/{wishId}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Deactivate a mobility wish")
    public ResponseEntity<Void> deactivateMobilityWish(
            @PathVariable UUID wishId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        mobilityService.deactivateMobilityWish(wishId, employeeId);
        return ResponseEntity.noContent().build();
    }

    // ==================== MATCHING & RECOMMENDATIONS ====================

    @GetMapping("/matching/postings")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get matching job postings for current employee")
    public ResponseEntity<List<JobPostingMatchDTO>> getMatchingPostings(@AuthenticationPrincipal Jwt jwt) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.getMatchingPostingsForEmployee(employeeId));
    }

    @GetMapping("/matching/candidates/{postingId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get matching candidates for a posting")
    public ResponseEntity<List<CandidateMatchDTO>> getMatchingCandidates(@PathVariable UUID postingId) {
        return ResponseEntity.ok(mobilityService.getMatchingCandidatesForPosting(postingId));
    }

    // ==================== DASHBOARDS ====================

    @GetMapping("/dashboard/employee")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get employee mobility dashboard")
    public ResponseEntity<EmployeeMobilityDashboardDTO> getEmployeeDashboard(@AuthenticationPrincipal Jwt jwt) {
        UUID employeeId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.getEmployeeMobilityDashboard(employeeId));
    }

    @GetMapping("/dashboard/manager")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get hiring manager dashboard")
    public ResponseEntity<HiringManagerDashboardDTO> getManagerDashboard(@AuthenticationPrincipal Jwt jwt) {
        UUID managerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(mobilityService.getHiringManagerDashboard(managerId));
    }

    @GetMapping("/dashboard/hr")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get HR mobility dashboard")
    public ResponseEntity<HRMobilityDashboardDTO> getHRDashboard() {
        return ResponseEntity.ok(mobilityService.getHRMobilityDashboard());
    }
}
