package com.epm.review.controller;

import com.epm.review.dto.*;
import com.epm.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
@Tag(name = "Talent Review", description = "APIs for talent review, 9-box matrix, calibration, and succession planning")
public class ReviewController {

    private final ReviewService reviewService;

    // ==================== TALENT REVIEW CAMPAIGNS ====================

    @PostMapping("/campaigns")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Create talent review campaign")
    public ResponseEntity<TalentReviewCampaignDTO> createCampaign(
            @Valid @RequestBody CreateCampaignRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createCampaign(request));
    }

    @GetMapping("/campaigns/{campaignId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get campaign by ID")
    public ResponseEntity<TalentReviewCampaignDTO> getCampaign(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.getCampaignById(campaignId));
    }

    @GetMapping("/campaigns")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get all campaigns with pagination")
    public ResponseEntity<Page<TalentReviewCampaignDTO>> getAllCampaigns(Pageable pageable) {
        return ResponseEntity.ok(reviewService.getAllCampaigns(pageable));
    }

    @GetMapping("/campaigns/active")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get active campaigns")
    public ResponseEntity<List<TalentReviewCampaignDTO>> getActiveCampaigns() {
        return ResponseEntity.ok(reviewService.getActiveCampaigns());
    }

    @PutMapping("/campaigns/{campaignId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Update campaign")
    public ResponseEntity<TalentReviewCampaignDTO> updateCampaign(
            @PathVariable UUID campaignId,
            @Valid @RequestBody UpdateCampaignRequest request) {
        return ResponseEntity.ok(reviewService.updateCampaign(campaignId, request));
    }

    @PostMapping("/campaigns/{campaignId}/open-assessment")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Open assessment phase")
    public ResponseEntity<TalentReviewCampaignDTO> openAssessment(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.openAssessmentPhase(campaignId));
    }

    @PostMapping("/campaigns/{campaignId}/close-assessment")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Close assessment phase")
    public ResponseEntity<TalentReviewCampaignDTO> closeAssessment(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.closeAssessmentPhase(campaignId));
    }

    @PostMapping("/campaigns/{campaignId}/start-calibration")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Start calibration phase")
    public ResponseEntity<TalentReviewCampaignDTO> startCalibration(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.startCalibrationPhase(campaignId));
    }

    @PostMapping("/campaigns/{campaignId}/complete")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Complete campaign")
    public ResponseEntity<TalentReviewCampaignDTO> completeCampaign(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.completeCampaign(campaignId));
    }

    @DeleteMapping("/campaigns/{campaignId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete campaign")
    public ResponseEntity<Void> deleteCampaign(@PathVariable UUID campaignId) {
        reviewService.deleteCampaign(campaignId);
        return ResponseEntity.noContent().build();
    }

    // ==================== TALENT ASSESSMENTS ====================

    @PostMapping("/assessments")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Create talent assessment")
    public ResponseEntity<TalentAssessmentDTO> createAssessment(
            @Valid @RequestBody CreateAssessmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createAssessment(request));
    }

    @GetMapping("/assessments/{assessmentId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get assessment by ID")
    public ResponseEntity<TalentAssessmentDTO> getAssessment(@PathVariable UUID assessmentId) {
        return ResponseEntity.ok(reviewService.getAssessmentById(assessmentId));
    }

    @GetMapping("/campaigns/{campaignId}/assessments")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get assessments for campaign")
    public ResponseEntity<Page<TalentAssessmentDTO>> getCampaignAssessments(
            @PathVariable UUID campaignId,
            Pageable pageable) {
        return ResponseEntity.ok(reviewService.getAssessmentsByCampaign(campaignId, pageable));
    }

    @GetMapping("/employees/{employeeId}/assessments")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get assessments for employee")
    public ResponseEntity<List<TalentAssessmentDTO>> getEmployeeAssessments(
            @PathVariable UUID employeeId) {
        return ResponseEntity.ok(reviewService.getAssessmentsByEmployee(employeeId));
    }

    @GetMapping("/managers/{managerId}/team-assessments")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get team assessments for manager")
    public ResponseEntity<List<TalentAssessmentDTO>> getTeamAssessments(
            @PathVariable UUID managerId,
            @RequestParam UUID campaignId) {
        return ResponseEntity.ok(reviewService.getTeamAssessments(managerId, campaignId));
    }

    @PutMapping("/assessments/{assessmentId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Update assessment")
    public ResponseEntity<TalentAssessmentDTO> updateAssessment(
            @PathVariable UUID assessmentId,
            @Valid @RequestBody UpdateAssessmentRequest request) {
        return ResponseEntity.ok(reviewService.updateAssessment(assessmentId, request));
    }

    @PostMapping("/assessments/{assessmentId}/submit")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Submit assessment")
    public ResponseEntity<TalentAssessmentDTO> submitAssessment(@PathVariable UUID assessmentId) {
        return ResponseEntity.ok(reviewService.submitAssessment(assessmentId));
    }

    @PostMapping("/assessments/{assessmentId}/finalize")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Finalize assessment after calibration")
    public ResponseEntity<TalentAssessmentDTO> finalizeAssessment(@PathVariable UUID assessmentId) {
        return ResponseEntity.ok(reviewService.finalizeAssessment(assessmentId));
    }

    @DeleteMapping("/assessments/{assessmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete assessment")
    public ResponseEntity<Void> deleteAssessment(@PathVariable UUID assessmentId) {
        reviewService.deleteAssessment(assessmentId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 9-BOX MATRIX ====================

    @GetMapping("/campaigns/{campaignId}/nine-box")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get 9-box matrix for campaign")
    public ResponseEntity<NineBoxMatrixDTO> getNineBoxMatrix(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.getNineBoxMatrix(campaignId));
    }

    @GetMapping("/campaigns/{campaignId}/nine-box/department/{departmentId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get 9-box matrix for department")
    public ResponseEntity<NineBoxMatrixDTO> getDepartmentNineBox(
            @PathVariable UUID campaignId,
            @PathVariable UUID departmentId) {
        return ResponseEntity.ok(reviewService.getNineBoxByDepartment(campaignId, departmentId));
    }

    @GetMapping("/nine-box/positions")
    @Operation(summary = "Get 9-box position definitions")
    public ResponseEntity<List<NineBoxPositionInfo>> getNineBoxPositions() {
        return ResponseEntity.ok(reviewService.getNineBoxPositionDefinitions());
    }

    // ==================== ASSESSMENT CRITERIA ====================

    @PostMapping("/assessments/{assessmentId}/criteria")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Add assessment criteria")
    public ResponseEntity<AssessmentCriteriaDTO> addCriteria(
            @PathVariable UUID assessmentId,
            @Valid @RequestBody CreateCriteriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addCriteria(assessmentId, request));
    }

    @GetMapping("/assessments/{assessmentId}/criteria")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get criteria for assessment")
    public ResponseEntity<List<AssessmentCriteriaDTO>> getAssessmentCriteria(
            @PathVariable UUID assessmentId) {
        return ResponseEntity.ok(reviewService.getCriteriaByAssessment(assessmentId));
    }

    @PutMapping("/criteria/{criteriaId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Update criteria")
    public ResponseEntity<AssessmentCriteriaDTO> updateCriteria(
            @PathVariable UUID criteriaId,
            @Valid @RequestBody UpdateCriteriaRequest request) {
        return ResponseEntity.ok(reviewService.updateCriteria(criteriaId, request));
    }

    @DeleteMapping("/criteria/{criteriaId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Delete criteria")
    public ResponseEntity<Void> deleteCriteria(@PathVariable UUID criteriaId) {
        reviewService.deleteCriteria(criteriaId);
        return ResponseEntity.noContent().build();
    }

    // ==================== CALIBRATION SESSIONS ====================

    @PostMapping("/calibration-sessions")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Create calibration session")
    public ResponseEntity<CalibrationSessionDTO> createCalibrationSession(
            @Valid @RequestBody CreateCalibrationSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createCalibrationSession(request));
    }

    @GetMapping("/calibration-sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get calibration session by ID")
    public ResponseEntity<CalibrationSessionDTO> getCalibrationSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(reviewService.getCalibrationSessionById(sessionId));
    }

    @GetMapping("/campaigns/{campaignId}/calibration-sessions")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get calibration sessions for campaign")
    public ResponseEntity<List<CalibrationSessionDTO>> getCampaignCalibrationSessions(
            @PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.getCalibrationSessionsByCampaign(campaignId));
    }

    @PutMapping("/calibration-sessions/{sessionId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Update calibration session")
    public ResponseEntity<CalibrationSessionDTO> updateCalibrationSession(
            @PathVariable UUID sessionId,
            @Valid @RequestBody UpdateCalibrationSessionRequest request) {
        return ResponseEntity.ok(reviewService.updateCalibrationSession(sessionId, request));
    }

    @PostMapping("/calibration-sessions/{sessionId}/start")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Start calibration session")
    public ResponseEntity<CalibrationSessionDTO> startCalibrationSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(reviewService.startCalibrationSession(sessionId));
    }

    @PostMapping("/calibration-sessions/{sessionId}/complete")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Complete calibration session")
    public ResponseEntity<CalibrationSessionDTO> completeCalibrationSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(reviewService.completeCalibrationSession(sessionId));
    }

    @DeleteMapping("/calibration-sessions/{sessionId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete calibration session")
    public ResponseEntity<Void> deleteCalibrationSession(@PathVariable UUID sessionId) {
        reviewService.deleteCalibrationSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    // ==================== CALIBRATION CHANGES ====================

    @PostMapping("/calibration-changes")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Record calibration change")
    public ResponseEntity<CalibrationChangeDTO> recordCalibrationChange(
            @Valid @RequestBody CreateCalibrationChangeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.recordCalibrationChange(request));
    }

    @GetMapping("/calibration-sessions/{sessionId}/changes")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get changes for calibration session")
    public ResponseEntity<List<CalibrationChangeDTO>> getSessionChanges(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(reviewService.getChangesBySession(sessionId));
    }

    @GetMapping("/assessments/{assessmentId}/calibration-history")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get calibration history for assessment")
    public ResponseEntity<List<CalibrationChangeDTO>> getAssessmentCalibrationHistory(
            @PathVariable UUID assessmentId) {
        return ResponseEntity.ok(reviewService.getCalibrationHistoryByAssessment(assessmentId));
    }

    // ==================== SUCCESSION PLANS ====================

    @PostMapping("/succession-plans")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Create succession plan")
    public ResponseEntity<SuccessionPlanDTO> createSuccessionPlan(
            @Valid @RequestBody CreateSuccessionPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createSuccessionPlan(request));
    }

    @GetMapping("/succession-plans/{planId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get succession plan by ID")
    public ResponseEntity<SuccessionPlanDTO> getSuccessionPlan(@PathVariable UUID planId) {
        return ResponseEntity.ok(reviewService.getSuccessionPlanById(planId));
    }

    @GetMapping("/succession-plans")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get all succession plans")
    public ResponseEntity<Page<SuccessionPlanDTO>> getAllSuccessionPlans(Pageable pageable) {
        return ResponseEntity.ok(reviewService.getAllSuccessionPlans(pageable));
    }

    @GetMapping("/succession-plans/critical")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get critical succession plans")
    public ResponseEntity<List<SuccessionPlanDTO>> getCriticalSuccessionPlans() {
        return ResponseEntity.ok(reviewService.getCriticalSuccessionPlans());
    }

    @GetMapping("/succession-plans/at-risk")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get at-risk succession plans (no ready candidates)")
    public ResponseEntity<List<SuccessionPlanDTO>> getAtRiskSuccessionPlans() {
        return ResponseEntity.ok(reviewService.getAtRiskSuccessionPlans());
    }

    @GetMapping("/positions/{positionId}/succession-plan")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get succession plan for position")
    public ResponseEntity<SuccessionPlanDTO> getPositionSuccessionPlan(@PathVariable UUID positionId) {
        return ResponseEntity.ok(reviewService.getSuccessionPlanByPosition(positionId));
    }

    @PutMapping("/succession-plans/{planId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Update succession plan")
    public ResponseEntity<SuccessionPlanDTO> updateSuccessionPlan(
            @PathVariable UUID planId,
            @Valid @RequestBody UpdateSuccessionPlanRequest request) {
        return ResponseEntity.ok(reviewService.updateSuccessionPlan(planId, request));
    }

    @DeleteMapping("/succession-plans/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete succession plan")
    public ResponseEntity<Void> deleteSuccessionPlan(@PathVariable UUID planId) {
        reviewService.deleteSuccessionPlan(planId);
        return ResponseEntity.noContent().build();
    }

    // ==================== SUCCESSION CANDIDATES ====================

    @PostMapping("/succession-plans/{planId}/candidates")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Add candidate to succession plan")
    public ResponseEntity<SuccessionCandidateDTO> addCandidate(
            @PathVariable UUID planId,
            @Valid @RequestBody AddCandidateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addCandidate(planId, request));
    }

    @GetMapping("/succession-plans/{planId}/candidates")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get candidates for succession plan")
    public ResponseEntity<List<SuccessionCandidateDTO>> getPlanCandidates(@PathVariable UUID planId) {
        return ResponseEntity.ok(reviewService.getCandidatesByPlan(planId));
    }

    @GetMapping("/employees/{employeeId}/succession-candidacies")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get succession candidacies for employee")
    public ResponseEntity<List<SuccessionCandidateDTO>> getEmployeeCandidacies(
            @PathVariable UUID employeeId) {
        return ResponseEntity.ok(reviewService.getCandidaciesByEmployee(employeeId));
    }

    @PutMapping("/candidates/{candidateId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Update succession candidate")
    public ResponseEntity<SuccessionCandidateDTO> updateCandidate(
            @PathVariable UUID candidateId,
            @Valid @RequestBody UpdateCandidateRequest request) {
        return ResponseEntity.ok(reviewService.updateCandidate(candidateId, request));
    }

    @PostMapping("/candidates/{candidateId}/promote")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Mark candidate as promoted")
    public ResponseEntity<SuccessionCandidateDTO> promoteCandidate(@PathVariable UUID candidateId) {
        return ResponseEntity.ok(reviewService.promoteCandidate(candidateId));
    }

    @DeleteMapping("/candidates/{candidateId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Remove candidate from succession plan")
    public ResponseEntity<Void> removeCandidate(@PathVariable UUID candidateId) {
        reviewService.removeCandidate(candidateId);
        return ResponseEntity.noContent().build();
    }

    // ==================== TALENT POOLS ====================

    @PostMapping("/talent-pools")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Create talent pool")
    public ResponseEntity<TalentPoolDTO> createTalentPool(
            @Valid @RequestBody CreateTalentPoolRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createTalentPool(request));
    }

    @GetMapping("/talent-pools/{poolId}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get talent pool by ID")
    public ResponseEntity<TalentPoolDTO> getTalentPool(@PathVariable UUID poolId) {
        return ResponseEntity.ok(reviewService.getTalentPoolById(poolId));
    }

    @GetMapping("/talent-pools")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get all talent pools")
    public ResponseEntity<Page<TalentPoolDTO>> getAllTalentPools(Pageable pageable) {
        return ResponseEntity.ok(reviewService.getAllTalentPools(pageable));
    }

    @GetMapping("/talent-pools/type/{poolType}")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get talent pools by type")
    public ResponseEntity<List<TalentPoolDTO>> getTalentPoolsByType(@PathVariable String poolType) {
        return ResponseEntity.ok(reviewService.getTalentPoolsByType(poolType));
    }

    @PutMapping("/talent-pools/{poolId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Update talent pool")
    public ResponseEntity<TalentPoolDTO> updateTalentPool(
            @PathVariable UUID poolId,
            @Valid @RequestBody UpdateTalentPoolRequest request) {
        return ResponseEntity.ok(reviewService.updateTalentPool(poolId, request));
    }

    @DeleteMapping("/talent-pools/{poolId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete talent pool")
    public ResponseEntity<Void> deleteTalentPool(@PathVariable UUID poolId) {
        reviewService.deleteTalentPool(poolId);
        return ResponseEntity.noContent().build();
    }

    // ==================== TALENT POOL MEMBERS ====================

    @PostMapping("/talent-pools/{poolId}/members")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Add member to talent pool")
    public ResponseEntity<TalentPoolMemberDTO> addMember(
            @PathVariable UUID poolId,
            @Valid @RequestBody AddPoolMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addPoolMember(poolId, request));
    }

    @GetMapping("/talent-pools/{poolId}/members")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get members of talent pool")
    public ResponseEntity<List<TalentPoolMemberDTO>> getPoolMembers(@PathVariable UUID poolId) {
        return ResponseEntity.ok(reviewService.getMembersByPool(poolId));
    }

    @GetMapping("/employees/{employeeId}/talent-pool-memberships")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get talent pool memberships for employee")
    public ResponseEntity<List<TalentPoolMemberDTO>> getEmployeeMemberships(
            @PathVariable UUID employeeId) {
        return ResponseEntity.ok(reviewService.getMembershipsByEmployee(employeeId));
    }

    @PutMapping("/pool-members/{memberId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Update pool member")
    public ResponseEntity<TalentPoolMemberDTO> updatePoolMember(
            @PathVariable UUID memberId,
            @Valid @RequestBody UpdatePoolMemberRequest request) {
        return ResponseEntity.ok(reviewService.updatePoolMember(memberId, request));
    }

    @PostMapping("/pool-members/{memberId}/graduate")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Graduate member from talent pool")
    public ResponseEntity<TalentPoolMemberDTO> graduateMember(@PathVariable UUID memberId) {
        return ResponseEntity.ok(reviewService.graduateMember(memberId));
    }

    @DeleteMapping("/pool-members/{memberId}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Remove member from talent pool")
    public ResponseEntity<Void> removeMember(@PathVariable UUID memberId) {
        reviewService.removePoolMember(memberId);
        return ResponseEntity.noContent().build();
    }

    // ==================== DASHBOARDS & ANALYTICS ====================

    @GetMapping("/campaigns/{campaignId}/dashboard")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get talent review dashboard for campaign")
    public ResponseEntity<TalentReviewDashboardDTO> getCampaignDashboard(
            @PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.getTalentReviewDashboard(campaignId));
    }

    @GetMapping("/managers/{managerId}/dashboard")
    @PreAuthorize("hasAnyRole('HR', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get manager's talent review dashboard")
    public ResponseEntity<ManagerReviewDashboardDTO> getManagerDashboard(
            @PathVariable UUID managerId,
            @RequestParam UUID campaignId) {
        return ResponseEntity.ok(reviewService.getManagerDashboard(managerId, campaignId));
    }

    @GetMapping("/analytics/hr")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get HR analytics dashboard")
    public ResponseEntity<HRAnalyticsDashboardDTO> getHRAnalytics(
            @RequestParam(required = false) UUID campaignId) {
        return ResponseEntity.ok(reviewService.getHRAnalyticsDashboard(campaignId));
    }

    @GetMapping("/analytics/succession")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get succession analytics")
    public ResponseEntity<SuccessionAnalyticsDTO> getSuccessionAnalytics() {
        return ResponseEntity.ok(reviewService.getSuccessionAnalytics());
    }

    @GetMapping("/analytics/nine-box-trends")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get 9-box distribution trends over time")
    public ResponseEntity<List<NineBoxTrendDTO>> getNineBoxTrends(
            @RequestParam(defaultValue = "4") int campaignCount) {
        return ResponseEntity.ok(reviewService.getNineBoxTrends(campaignCount));
    }

    @GetMapping("/analytics/retention-risk")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Get retention risk analysis")
    public ResponseEntity<RetentionRiskAnalysisDTO> getRetentionRiskAnalysis(
            @RequestParam(required = false) UUID campaignId) {
        return ResponseEntity.ok(reviewService.getRetentionRiskAnalysis(campaignId));
    }

    // ==================== REPORTS ====================

    @GetMapping("/campaigns/{campaignId}/report")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Generate campaign report")
    public ResponseEntity<CampaignReportDTO> generateCampaignReport(@PathVariable UUID campaignId) {
        return ResponseEntity.ok(reviewService.generateCampaignReport(campaignId));
    }

    @GetMapping("/succession-plans/{planId}/report")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Generate succession plan report")
    public ResponseEntity<SuccessionPlanReportDTO> generateSuccessionPlanReport(
            @PathVariable UUID planId) {
        return ResponseEntity.ok(reviewService.generateSuccessionPlanReport(planId));
    }

    @GetMapping("/talent-pools/{poolId}/report")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    @Operation(summary = "Generate talent pool report")
    public ResponseEntity<TalentPoolReportDTO> generateTalentPoolReport(@PathVariable UUID poolId) {
        return ResponseEntity.ok(reviewService.generateTalentPoolReport(poolId));
    }
}
