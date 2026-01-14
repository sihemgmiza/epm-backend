package com.epm.review.service;

import com.epm.review.dto.*;
import com.epm.review.entity.*;
import com.epm.review.repository.*;
import com.epm.common.exception.BusinessRuleException;
import com.epm.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReviewService {

    private final TalentReviewCampaignRepository campaignRepository;
    private final TalentAssessmentRepository assessmentRepository;
    private final AssessmentCriteriaRepository criteriaRepository;
    private final CalibrationSessionRepository sessionRepository;
    private final CalibrationChangeRepository changeRepository;
    private final SuccessionPlanRepository successionPlanRepository;
    private final SuccessionCandidateRepository candidateRepository;
    private final TalentPoolRepository poolRepository;
    private final TalentPoolMemberRepository memberRepository;

    // ==================== CAMPAIGN MANAGEMENT ====================

    public TalentReviewCampaignDTO createCampaign(CreateCampaignRequest request) {
        String campaignCode = generateCampaignCode(request.getYear());

        TalentReviewCampaign campaign = TalentReviewCampaign.builder()
                .campaignCode(campaignCode)
                .name(request.getName())
                .description(request.getDescription())
                .year(request.getYear())
                .periodType(TalentReviewCampaign.PeriodType.valueOf(request.getPeriodType()))
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .assessmentStartDate(request.getAssessmentStartDate())
                .assessmentEndDate(request.getAssessmentEndDate())
                .calibrationStartDate(request.getCalibrationStartDate())
                .calibrationEndDate(request.getCalibrationEndDate())
                .organizationId(request.getOrganizationId())
                .includedDepartments(request.getIncludedDepartments())
                .excludedEmployees(request.getExcludedEmployees())
                .minTenureMonths(request.getMinTenureMonths() != null ? request.getMinTenureMonths() : 6)
                .includeManagers(request.getIncludeManagers() != null ? request.getIncludeManagers() : true)
                .includeNonManagers(request.getIncludeNonManagers() != null ? request.getIncludeNonManagers() : true)
                .status(TalentReviewCampaign.CampaignStatus.DRAFT)
                .build();

        campaign = campaignRepository.save(campaign);
        log.info("Created talent review campaign: {}", campaignCode);
        return mapToCampaignDTO(campaign);
    }

    public TalentReviewCampaignDTO updateCampaign(UUID campaignId, UpdateCampaignRequest request) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        if (campaign.getStatus() != TalentReviewCampaign.CampaignStatus.DRAFT) {
            throw new BusinessRuleException("Can only update campaigns in DRAFT status");
        }

        if (request.getName() != null) campaign.setName(request.getName());
        if (request.getDescription() != null) campaign.setDescription(request.getDescription());
        if (request.getAssessmentStartDate() != null) campaign.setAssessmentStartDate(request.getAssessmentStartDate());
        if (request.getAssessmentEndDate() != null) campaign.setAssessmentEndDate(request.getAssessmentEndDate());
        if (request.getCalibrationStartDate() != null) campaign.setCalibrationStartDate(request.getCalibrationStartDate());
        if (request.getCalibrationEndDate() != null) campaign.setCalibrationEndDate(request.getCalibrationEndDate());
        if (request.getIncludedDepartments() != null) campaign.setIncludedDepartments(request.getIncludedDepartments());
        if (request.getExcludedEmployees() != null) campaign.setExcludedEmployees(request.getExcludedEmployees());

        return mapToCampaignDTO(campaignRepository.save(campaign));
    }

    public TalentReviewCampaignDTO launchCampaign(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        if (campaign.getStatus() != TalentReviewCampaign.CampaignStatus.DRAFT) {
            throw new BusinessRuleException("Can only launch campaigns in DRAFT status");
        }

        campaign.setStatus(TalentReviewCampaign.CampaignStatus.ASSESSMENT_OPEN);
        log.info("Launched talent review campaign: {}", campaign.getCampaignCode());
        return mapToCampaignDTO(campaignRepository.save(campaign));
    }

    public TalentReviewCampaignDTO closeAssessments(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        if (campaign.getStatus() != TalentReviewCampaign.CampaignStatus.ASSESSMENT_OPEN) {
            throw new BusinessRuleException("Campaign assessments are not open");
        }

        campaign.setStatus(TalentReviewCampaign.CampaignStatus.ASSESSMENT_CLOSED);
        log.info("Closed assessments for campaign: {}", campaign.getCampaignCode());
        return mapToCampaignDTO(campaignRepository.save(campaign));
    }

    public TalentReviewCampaignDTO startCalibration(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        if (campaign.getStatus() != TalentReviewCampaign.CampaignStatus.ASSESSMENT_CLOSED) {
            throw new BusinessRuleException("Assessments must be closed before starting calibration");
        }

        campaign.setStatus(TalentReviewCampaign.CampaignStatus.CALIBRATION_IN_PROGRESS);
        log.info("Started calibration for campaign: {}", campaign.getCampaignCode());
        return mapToCampaignDTO(campaignRepository.save(campaign));
    }

    public TalentReviewCampaignDTO completeCampaign(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        campaign.setStatus(TalentReviewCampaign.CampaignStatus.COMPLETED);
        log.info("Completed talent review campaign: {}", campaign.getCampaignCode());
        return mapToCampaignDTO(campaignRepository.save(campaign));
    }

    @Cacheable(value = "campaigns", key = "#campaignId")
    @Transactional(readOnly = true)
    public TalentReviewCampaignDTO getCampaign(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));
        return mapToCampaignDTO(campaign);
    }

    @Transactional(readOnly = true)
    public List<TalentReviewCampaignDTO> getActiveCampaigns() {
        return campaignRepository.findActiveCampaigns(LocalDate.now()).stream()
                .map(this::mapToCampaignDTO)
                .collect(Collectors.toList());
    }

    // ==================== ASSESSMENT MANAGEMENT ====================

    public TalentAssessmentDTO createAssessment(UUID assessorId, CreateAssessmentRequest request) {
        TalentReviewCampaign campaign = campaignRepository.findById(request.getCampaignId())
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", request.getCampaignId()));

        if (campaign.getStatus() != TalentReviewCampaign.CampaignStatus.ASSESSMENT_OPEN) {
            throw new BusinessRuleException("Campaign is not open for assessments");
        }

        if (assessmentRepository.existsByCampaignIdAndEmployeeId(request.getCampaignId(), request.getEmployeeId())) {
            throw new BusinessRuleException("Assessment already exists for this employee in this campaign");
        }

        TalentAssessment assessment = TalentAssessment.builder()
                .campaign(campaign)
                .employeeId(request.getEmployeeId())
                .assessorId(assessorId)
                .performanceRating(request.getPerformanceRating() != null ?
                        TalentAssessment.PerformanceRating.valueOf(request.getPerformanceRating()) : null)
                .performanceScore(request.getPerformanceScore())
                .performanceJustification(request.getPerformanceJustification())
                .potentialRating(request.getPotentialRating() != null ?
                        TalentAssessment.PotentialRating.valueOf(request.getPotentialRating()) : null)
                .potentialScore(request.getPotentialScore())
                .potentialJustification(request.getPotentialJustification())
                .talentClassification(request.getTalentClassification() != null ?
                        TalentAssessment.TalentClassification.valueOf(request.getTalentClassification()) : null)
                .retentionRisk(request.getRetentionRisk() != null ?
                        TalentAssessment.RetentionRisk.valueOf(request.getRetentionRisk()) : null)
                .flightRiskFactors(request.getFlightRiskFactors())
                .developmentFocus(request.getDevelopmentFocus() != null ?
                        TalentAssessment.DevelopmentFocus.valueOf(request.getDevelopmentFocus()) : null)
                .developmentRecommendations(request.getDevelopmentRecommendations())
                .promotionReadiness(request.getPromotionReadiness() != null ?
                        TalentAssessment.PromotionReadiness.valueOf(request.getPromotionReadiness()) : null)
                .targetRole(request.getTargetRole())
                .targetTimelineMonths(request.getTargetTimelineMonths())
                .strengths(request.getStrengths())
                .areasForImprovement(request.getAreasForImprovement())
                .managerComments(request.getManagerComments())
                .status(TalentAssessment.AssessmentStatus.DRAFT)
                .build();

        // Calculate 9-box position
        if (assessment.getPerformanceRating() != null && assessment.getPotentialRating() != null) {
            assessment.setNineBoxPosition(calculateNineBoxPosition(
                    assessment.getPerformanceRating(), assessment.getPotentialRating()));
        }

        assessment = assessmentRepository.save(assessment);

        // Add criteria
        if (request.getCriteria() != null) {
            for (AssessmentCriteriaRequest criteriaReq : request.getCriteria()) {
                AssessmentCriteria criteria = AssessmentCriteria.builder()
                        .assessment(assessment)
                        .criteriaName(criteriaReq.getCriteriaName())
                        .criteriaType(AssessmentCriteria.CriteriaType.valueOf(criteriaReq.getCriteriaType()))
                        .score(criteriaReq.getScore())
                        .maxScore(criteriaReq.getMaxScore() != null ? criteriaReq.getMaxScore() : 5)
                        .weight(criteriaReq.getWeight() != null ? criteriaReq.getWeight() : 1.0)
                        .comments(criteriaReq.getComments())
                        .build();
                criteriaRepository.save(criteria);
            }
        }

        log.info("Created assessment for employee {} in campaign {}", request.getEmployeeId(), campaign.getCampaignCode());
        return mapToAssessmentDTO(assessmentRepository.findById(assessment.getId()).orElseThrow());
    }

    public TalentAssessmentDTO updateAssessment(UUID assessmentId, UpdateAssessmentRequest request) {
        TalentAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", assessmentId));

        if (assessment.getStatus() != TalentAssessment.AssessmentStatus.DRAFT) {
            throw new BusinessRuleException("Can only update assessments in DRAFT status");
        }

        if (request.getPerformanceRating() != null) {
            assessment.setPerformanceRating(TalentAssessment.PerformanceRating.valueOf(request.getPerformanceRating()));
        }
        if (request.getPerformanceScore() != null) assessment.setPerformanceScore(request.getPerformanceScore());
        if (request.getPerformanceJustification() != null) assessment.setPerformanceJustification(request.getPerformanceJustification());
        if (request.getPotentialRating() != null) {
            assessment.setPotentialRating(TalentAssessment.PotentialRating.valueOf(request.getPotentialRating()));
        }
        if (request.getPotentialScore() != null) assessment.setPotentialScore(request.getPotentialScore());
        if (request.getPotentialJustification() != null) assessment.setPotentialJustification(request.getPotentialJustification());
        if (request.getTalentClassification() != null) {
            assessment.setTalentClassification(TalentAssessment.TalentClassification.valueOf(request.getTalentClassification()));
        }
        if (request.getRetentionRisk() != null) {
            assessment.setRetentionRisk(TalentAssessment.RetentionRisk.valueOf(request.getRetentionRisk()));
        }
        if (request.getFlightRiskFactors() != null) assessment.setFlightRiskFactors(request.getFlightRiskFactors());
        if (request.getDevelopmentFocus() != null) {
            assessment.setDevelopmentFocus(TalentAssessment.DevelopmentFocus.valueOf(request.getDevelopmentFocus()));
        }
        if (request.getDevelopmentRecommendations() != null) assessment.setDevelopmentRecommendations(request.getDevelopmentRecommendations());
        if (request.getPromotionReadiness() != null) {
            assessment.setPromotionReadiness(TalentAssessment.PromotionReadiness.valueOf(request.getPromotionReadiness()));
        }
        if (request.getTargetRole() != null) assessment.setTargetRole(request.getTargetRole());
        if (request.getTargetTimelineMonths() != null) assessment.setTargetTimelineMonths(request.getTargetTimelineMonths());
        if (request.getStrengths() != null) assessment.setStrengths(request.getStrengths());
        if (request.getAreasForImprovement() != null) assessment.setAreasForImprovement(request.getAreasForImprovement());
        if (request.getManagerComments() != null) assessment.setManagerComments(request.getManagerComments());

        // Recalculate 9-box position
        if (assessment.getPerformanceRating() != null && assessment.getPotentialRating() != null) {
            assessment.setNineBoxPosition(calculateNineBoxPosition(
                    assessment.getPerformanceRating(), assessment.getPotentialRating()));
        }

        return mapToAssessmentDTO(assessmentRepository.save(assessment));
    }

    public TalentAssessmentDTO submitAssessment(UUID assessmentId) {
        TalentAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", assessmentId));

        if (assessment.getStatus() != TalentAssessment.AssessmentStatus.DRAFT) {
            throw new BusinessRuleException("Assessment is not in draft status");
        }

        // Validate required fields
        if (assessment.getPerformanceRating() == null || assessment.getPotentialRating() == null) {
            throw new BusinessRuleException("Performance and potential ratings are required");
        }

        assessment.setStatus(TalentAssessment.AssessmentStatus.SUBMITTED);
        assessment.setSubmittedAt(LocalDateTime.now());

        log.info("Submitted assessment: {}", assessmentId);
        return mapToAssessmentDTO(assessmentRepository.save(assessment));
    }

    public TalentAssessmentDTO calibrateAssessment(UUID assessmentId, UUID calibratorId, CalibrateAssessmentRequest request) {
        TalentAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", assessmentId));

        if (assessment.getStatus() != TalentAssessment.AssessmentStatus.SUBMITTED) {
            throw new BusinessRuleException("Only submitted assessments can be calibrated");
        }

        // Save original values
        assessment.setOriginalPerformanceRating(assessment.getPerformanceRating());
        assessment.setOriginalPotentialRating(assessment.getPotentialRating());
        assessment.setOriginalNineBoxPosition(assessment.getNineBoxPosition());

        // Apply calibration
        if (request.getPerformanceRating() != null) {
            assessment.setPerformanceRating(TalentAssessment.PerformanceRating.valueOf(request.getPerformanceRating()));
        }
        if (request.getPotentialRating() != null) {
            assessment.setPotentialRating(TalentAssessment.PotentialRating.valueOf(request.getPotentialRating()));
        }

        // Recalculate 9-box
        assessment.setNineBoxPosition(calculateNineBoxPosition(
                assessment.getPerformanceRating(), assessment.getPotentialRating()));

        assessment.setCalibrationNotes(request.getCalibrationNotes());
        assessment.setCalibrated(true);
        assessment.setCalibratedAt(LocalDateTime.now());
        assessment.setCalibratedBy(calibratorId);
        assessment.setStatus(TalentAssessment.AssessmentStatus.CALIBRATED);

        log.info("Calibrated assessment: {}", assessmentId);
        return mapToAssessmentDTO(assessmentRepository.save(assessment));
    }

    @Transactional(readOnly = true)
    public TalentAssessmentDTO getAssessment(UUID assessmentId) {
        TalentAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", assessmentId));
        return mapToAssessmentDTO(assessment);
    }

    @Transactional(readOnly = true)
    public List<TalentAssessmentDTO> getEmployeeAssessments(UUID employeeId) {
        return assessmentRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToAssessmentDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<TalentAssessmentDTO> getCampaignAssessments(UUID campaignId, Pageable pageable) {
        return assessmentRepository.findByCampaignId(campaignId, pageable)
                .map(this::mapToAssessmentDTO);
    }

    // ==================== 9-BOX MATRIX ====================

    @Transactional(readOnly = true)
    public NineBoxMatrixDTO getNineBoxMatrix(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        List<TalentAssessment> assessments = assessmentRepository.findByCampaignId(campaignId);
        int totalEmployees = assessments.size();

        // Group by 9-box position
        Map<TalentAssessment.NineBoxPosition, List<TalentAssessment>> grouped = assessments.stream()
                .filter(a -> a.getNineBoxPosition() != null)
                .collect(Collectors.groupingBy(TalentAssessment::getNineBoxPosition));

        List<NineBoxCellDTO> cells = new ArrayList<>();
        for (TalentAssessment.NineBoxPosition position : TalentAssessment.NineBoxPosition.values()) {
            List<TalentAssessment> positionAssessments = grouped.getOrDefault(position, List.of());
            cells.add(NineBoxCellDTO.builder()
                    .position(position.name())
                    .displayName(getPositionDisplayName(position))
                    .count(positionAssessments.size())
                    .percentage(totalEmployees > 0 ? (positionAssessments.size() * 100.0) / totalEmployees : 0)
                    .employees(positionAssessments.stream()
                            .map(a -> NineBoxEmployeeDTO.builder()
                                    .employeeId(a.getEmployeeId())
                                    .performanceRating(a.getPerformanceRating().name())
                                    .potentialRating(a.getPotentialRating().name())
                                    .retentionRisk(a.getRetentionRisk() != null ? a.getRetentionRisk().name() : null)
                                    .promotionReadiness(a.getPromotionReadiness() != null ? a.getPromotionReadiness().name() : null)
                                    .build())
                            .collect(Collectors.toList()))
                    .build());
        }

        // Distribution counts
        Map<String, Integer> performanceDistribution = assessments.stream()
                .filter(a -> a.getPerformanceRating() != null)
                .collect(Collectors.groupingBy(a -> a.getPerformanceRating().name(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));

        Map<String, Integer> potentialDistribution = assessments.stream()
                .filter(a -> a.getPotentialRating() != null)
                .collect(Collectors.groupingBy(a -> a.getPotentialRating().name(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));

        return NineBoxMatrixDTO.builder()
                .campaignId(campaignId)
                .campaignName(campaign.getName())
                .totalEmployees(totalEmployees)
                .cells(cells)
                .performanceDistribution(performanceDistribution)
                .potentialDistribution(potentialDistribution)
                .build();
    }

    // ==================== CALIBRATION SESSIONS ====================

    public CalibrationSessionDTO createCalibrationSession(CreateCalibrationSessionRequest request) {
        TalentReviewCampaign campaign = campaignRepository.findById(request.getCampaignId())
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", request.getCampaignId()));

        String sessionCode = generateSessionCode(campaign.getCampaignCode());

        CalibrationSession session = CalibrationSession.builder()
                .campaign(campaign)
                .sessionCode(sessionCode)
                .name(request.getName())
                .description(request.getDescription())
                .scheduledDate(request.getScheduledDate())
                .facilitatorId(request.getFacilitatorId())
                .participantIds(request.getParticipantIds())
                .departmentId(request.getDepartmentId())
                .location(request.getLocation())
                .virtualLink(request.getVirtualLink())
                .status(CalibrationSession.SessionStatus.SCHEDULED)
                .build();

        session = sessionRepository.save(session);
        log.info("Created calibration session: {}", sessionCode);
        return mapToSessionDTO(session);
    }

    public CalibrationSessionDTO startSession(UUID sessionId) {
        CalibrationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("CalibrationSession", "id", sessionId));

        session.setStatus(CalibrationSession.SessionStatus.IN_PROGRESS);
        session.setActualStart(LocalDateTime.now());
        return mapToSessionDTO(sessionRepository.save(session));
    }

    public CalibrationSessionDTO completeSession(UUID sessionId, String meetingNotes, String decisionsSummary) {
        CalibrationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("CalibrationSession", "id", sessionId));

        session.setStatus(CalibrationSession.SessionStatus.COMPLETED);
        session.setActualEnd(LocalDateTime.now());
        session.setMeetingNotes(meetingNotes);
        session.setDecisionsSummary(decisionsSummary);
        session.setEmployeesCalibratedCount((int) changeRepository.countBySessionId(sessionId));

        return mapToSessionDTO(sessionRepository.save(session));
    }

    @Transactional(readOnly = true)
    public List<CalibrationSessionDTO> getCampaignSessions(UUID campaignId) {
        return sessionRepository.findByCampaignId(campaignId).stream()
                .map(this::mapToSessionDTO)
                .collect(Collectors.toList());
    }

    // ==================== SUCCESSION PLANNING ====================

    public SuccessionPlanDTO createSuccessionPlan(CreateSuccessionPlanRequest request) {
        if (successionPlanRepository.findByPositionId(request.getPositionId()).isPresent()) {
            throw new BusinessRuleException("Succession plan already exists for this position");
        }

        SuccessionPlan plan = SuccessionPlan.builder()
                .positionId(request.getPositionId())
                .positionTitle(request.getPositionTitle())
                .incumbentId(request.getIncumbentId())
                .departmentId(request.getDepartmentId())
                .criticality(SuccessionPlan.PositionCriticality.valueOf(request.getCriticality()))
                .riskLevel(request.getRiskLevel() != null ?
                        SuccessionPlan.RiskLevel.valueOf(request.getRiskLevel()) : null)
                .riskFactors(request.getRiskFactors())
                .expectedVacancyDate(request.getExpectedVacancyDate())
                .vacancyReason(request.getVacancyReason())
                .notes(request.getNotes())
                .status(SuccessionPlan.PlanStatus.ACTIVE)
                .build();

        plan = successionPlanRepository.save(plan);
        log.info("Created succession plan for position: {}", request.getPositionTitle());
        return mapToSuccessionPlanDTO(plan);
    }

    public SuccessionCandidateDTO addCandidate(UUID planId, AddSuccessionCandidateRequest request) {
        SuccessionPlan plan = successionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionPlan", "id", planId));

        if (candidateRepository.existsByPlanIdAndCandidateId(planId, request.getCandidateId())) {
            throw new BusinessRuleException("Candidate already exists in this succession plan");
        }

        SuccessionCandidate candidate = SuccessionCandidate.builder()
                .plan(plan)
                .candidateId(request.getCandidateId())
                .priority(request.getPriority() != null ? request.getPriority() : 1)
                .readiness(SuccessionCandidate.Readiness.valueOf(request.getReadiness()))
                .developmentActions(request.getDevelopmentActions())
                .strengths(request.getStrengths() != null ? String.join(", ", request.getStrengths()) : null)
                .developmentNeeds(request.getDevelopmentNeeds() != null ? String.join(", ", request.getDevelopmentNeeds()) : null)
                .interestLevel(request.getInterestLevel() != null ?
                        SuccessionCandidate.InterestLevel.valueOf(request.getInterestLevel()) : null)
                .mobilityConstraints(request.getMobilityConstraints())
                .mentorId(request.getMentorId())
                .notes(request.getNotes())
                .status(SuccessionCandidate.CandidateStatus.ACTIVE)
                .assessmentDate(LocalDate.now())
                .build();

        candidate = candidateRepository.save(candidate);
        log.info("Added candidate {} to succession plan {}", request.getCandidateId(), planId);
        return mapToCandidateDTO(candidate);
    }

    @Transactional(readOnly = true)
    public SuccessionPlanDTO getSuccessionPlan(UUID planId) {
        SuccessionPlan plan = successionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionPlan", "id", planId));
        return mapToSuccessionPlanDTO(plan);
    }

    @Transactional(readOnly = true)
    public List<SuccessionPlanDTO> getCriticalSuccessionPlans() {
        return successionPlanRepository.findByCriticality(SuccessionPlan.PositionCriticality.CRITICAL).stream()
                .map(this::mapToSuccessionPlanDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SuccessionAnalyticsDTO getSuccessionAnalytics() {
        List<SuccessionPlan> allPlans = successionPlanRepository.findByStatus(SuccessionPlan.PlanStatus.ACTIVE);
        List<SuccessionPlan> plansWithoutCandidates = successionPlanRepository.findPlansWithoutCandidates();

        int criticalRoles = (int) allPlans.stream()
                .filter(p -> p.getCriticality() == SuccessionPlan.PositionCriticality.CRITICAL)
                .count();

        long readyNow = candidateRepository.findByReadiness(SuccessionCandidate.Readiness.READY_NOW).size();

        Map<String, Integer> plansByCriticality = successionPlanRepository.countByCriticality().stream()
                .collect(Collectors.toMap(
                        arr -> ((SuccessionPlan.PositionCriticality) arr[0]).name(),
                        arr -> ((Long) arr[1]).intValue()
                ));

        Map<String, Integer> plansByRiskLevel = successionPlanRepository.countByRiskLevel().stream()
                .collect(Collectors.toMap(
                        arr -> arr[0] != null ? ((SuccessionPlan.RiskLevel) arr[0]).name() : "UNKNOWN",
                        arr -> ((Long) arr[1]).intValue()
                ));

        return SuccessionAnalyticsDTO.builder()
                .totalPlans(allPlans.size())
                .criticalRoles(criticalRoles)
                .rolesWithSuccessor(allPlans.size() - plansWithoutCandidates.size())
                .rolesWithoutSuccessor(plansWithoutCandidates.size())
                .coverageRate(allPlans.isEmpty() ? 0 :
                        ((allPlans.size() - plansWithoutCandidates.size()) * 100.0) / allPlans.size())
                .readyNowCandidates((int) readyNow)
                .plansByCriticality(plansByCriticality)
                .plansByRiskLevel(plansByRiskLevel)
                .atRiskPlans(successionPlanRepository.findHighRiskPlans(
                                List.of(SuccessionPlan.RiskLevel.HIGH, SuccessionPlan.RiskLevel.CRITICAL)).stream()
                        .map(this::mapToSuccessionPlanDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    // ==================== TALENT POOLS ====================

    public TalentPoolDTO createTalentPool(UUID creatorId, CreateTalentPoolRequest request) {
        String poolCode = generatePoolCode(request.getPoolType());

        TalentPool pool = TalentPool.builder()
                .poolCode(poolCode)
                .name(request.getName())
                .description(request.getDescription())
                .poolType(TalentPool.PoolType.valueOf(request.getPoolType()))
                .eligibilityCriteria(request.getEligibilityCriteria())
                .targetSize(request.getTargetSize())
                .currentSize(0)
                .organizationId(request.getOrganizationId())
                .ownerId(creatorId)
                .status(TalentPool.PoolStatus.ACTIVE)
                .build();

        pool = poolRepository.save(pool);
        log.info("Created talent pool: {}", poolCode);
        return mapToPoolDTO(pool);
    }

    public TalentPoolMemberDTO addPoolMember(UUID poolId, UUID addedBy, AddPoolMemberRequest request) {
        TalentPool pool = poolRepository.findById(poolId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentPool", "id", poolId));

        if (memberRepository.existsByPoolIdAndEmployeeId(poolId, request.getEmployeeId())) {
            throw new BusinessRuleException("Employee is already a member of this pool");
        }

        TalentPoolMember member = TalentPoolMember.builder()
                .pool(pool)
                .employeeId(request.getEmployeeId())
                .addedDate(LocalDate.now())
                .addedBy(addedBy)
                .nominationReason(request.getNominationReason())
                .developmentPlan(request.getDevelopmentPlan())
                .notes(request.getNotes())
                .status(TalentPoolMember.MemberStatus.ACTIVE)
                .build();

        member = memberRepository.save(member);

        // Update pool size
        pool.setCurrentSize((int) memberRepository.countActiveMembersByPool(poolId));
        poolRepository.save(pool);

        log.info("Added member {} to talent pool {}", request.getEmployeeId(), poolId);
        return mapToMemberDTO(member);
    }

    @Transactional(readOnly = true)
    public TalentPoolDTO getTalentPool(UUID poolId) {
        TalentPool pool = poolRepository.findById(poolId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentPool", "id", poolId));
        return mapToPoolDTO(pool);
    }

    @Transactional(readOnly = true)
    public List<TalentPoolDTO> getEmployeePools(UUID employeeId) {
        return memberRepository.findActivePoolsByEmployee(employeeId).stream()
                .map(m -> mapToPoolDTO(m.getPool()))
                .collect(Collectors.toList());
    }

    // ==================== DASHBOARDS ====================

    @Transactional(readOnly = true)
    public TalentReviewDashboardDTO getTalentReviewDashboard(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        long totalAssessments = campaignRepository.countAssessmentsByCampaign(campaignId);
        long completedAssessments = campaignRepository.countAssessmentsByCampaignAndStatus(
                campaignId, TalentAssessment.AssessmentStatus.SUBMITTED);

        Map<String, Integer> nineBoxDistribution = assessmentRepository.countByNineBoxPosition(campaignId).stream()
                .collect(Collectors.toMap(
                        arr -> ((TalentAssessment.NineBoxPosition) arr[0]).name(),
                        arr -> ((Long) arr[1]).intValue()
                ));

        Map<String, Integer> talentClassification = assessmentRepository.countByTalentClassification(campaignId).stream()
                .collect(Collectors.toMap(
                        arr -> ((TalentAssessment.TalentClassification) arr[0]).name(),
                        arr -> ((Long) arr[1]).intValue()
                ));

        Map<String, Integer> retentionRisk = assessmentRepository.countByRetentionRisk(campaignId).stream()
                .collect(Collectors.toMap(
                        arr -> ((TalentAssessment.RetentionRisk) arr[0]).name(),
                        arr -> ((Long) arr[1]).intValue()
                ));

        Map<String, Integer> promotionReadiness = assessmentRepository.countByPromotionReadiness(campaignId).stream()
                .collect(Collectors.toMap(
                        arr -> ((TalentAssessment.PromotionReadiness) arr[0]).name(),
                        arr -> ((Long) arr[1]).intValue()
                ));

        List<CalibrationSession> upcomingSessions = sessionRepository.findByCampaignIdAndStatus(
                campaignId, CalibrationSession.SessionStatus.SCHEDULED);

        return TalentReviewDashboardDTO.builder()
                .campaignId(campaignId)
                .campaignName(campaign.getName())
                .campaignStatus(campaign.getStatus().name())
                .totalEmployees((int) totalAssessments)
                .assessmentsCompleted((int) completedAssessments)
                .assessmentsPending((int) (totalAssessments - completedAssessments))
                .completionRate(totalAssessments > 0 ? (completedAssessments * 100.0) / totalAssessments : 0)
                .nineBoxDistribution(nineBoxDistribution)
                .talentClassificationDistribution(talentClassification)
                .retentionRiskDistribution(retentionRisk)
                .promotionReadinessDistribution(promotionReadiness)
                .upcomingSessions(upcomingSessions.stream().map(this::mapToSessionDTO).collect(Collectors.toList()))
                .build();
    }

    @Transactional(readOnly = true)
    public ManagerTalentDashboardDTO getManagerTalentDashboard(UUID managerId) {
        List<TalentAssessment> teamAssessments = assessmentRepository.findTeamAssessments(managerId);

        long completed = teamAssessments.stream()
                .filter(a -> a.getStatus() != TalentAssessment.AssessmentStatus.DRAFT)
                .count();

        Map<String, Integer> nineBoxDistribution = teamAssessments.stream()
                .filter(a -> a.getNineBoxPosition() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getNineBoxPosition().name(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        long highPotential = teamAssessments.stream()
                .filter(a -> a.getTalentClassification() == TalentAssessment.TalentClassification.HIGH_POTENTIAL)
                .count();

        long topPerformer = teamAssessments.stream()
                .filter(a -> a.getTalentClassification() == TalentAssessment.TalentClassification.TOP_TALENT)
                .count();

        long retentionRisk = teamAssessments.stream()
                .filter(a -> a.getRetentionRisk() == TalentAssessment.RetentionRisk.HIGH ||
                             a.getRetentionRisk() == TalentAssessment.RetentionRisk.CRITICAL)
                .count();

        return ManagerTalentDashboardDTO.builder()
                .managerId(managerId)
                .teamSize(teamAssessments.size())
                .assessmentsCompleted((int) completed)
                .assessmentsPending(teamAssessments.size() - (int) completed)
                .teamNineBoxDistribution(nineBoxDistribution)
                .highPotentialCount((int) highPotential)
                .topPerformerCount((int) topPerformer)
                .retentionRiskCount((int) retentionRisk)
                .teamAssessments(teamAssessments.stream().map(this::mapToAssessmentDTO).collect(Collectors.toList()))
                .build();
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private TalentAssessment.NineBoxPosition calculateNineBoxPosition(
            TalentAssessment.PerformanceRating performance,
            TalentAssessment.PotentialRating potential) {

        if (performance == TalentAssessment.PerformanceRating.EXCEEDS_EXPECTATIONS) {
            return switch (potential) {
                case HIGH -> TalentAssessment.NineBoxPosition.STAR;
                case MODERATE -> TalentAssessment.NineBoxPosition.HIGH_PERFORMER;
                case LOW -> TalentAssessment.NineBoxPosition.SOLID_PERFORMER;
            };
        } else if (performance == TalentAssessment.PerformanceRating.MEETS_EXPECTATIONS) {
            return switch (potential) {
                case HIGH -> TalentAssessment.NineBoxPosition.FUTURE_STAR;
                case MODERATE -> TalentAssessment.NineBoxPosition.KEY_PLAYER;
                case LOW -> TalentAssessment.NineBoxPosition.AVERAGE_PERFORMER;
            };
        } else { // BELOW_EXPECTATIONS
            return switch (potential) {
                case HIGH -> TalentAssessment.NineBoxPosition.ENIGMA;
                case MODERATE -> TalentAssessment.NineBoxPosition.INCONSISTENT;
                case LOW -> TalentAssessment.NineBoxPosition.UNDERPERFORMER;
            };
        }
    }

    private String getPositionDisplayName(TalentAssessment.NineBoxPosition position) {
        return switch (position) {
            case STAR -> "Star (High Perf/High Pot)";
            case FUTURE_STAR -> "Future Star (Med Perf/High Pot)";
            case ENIGMA -> "Enigma (Low Perf/High Pot)";
            case HIGH_PERFORMER -> "High Performer (High Perf/Med Pot)";
            case KEY_PLAYER -> "Key Player (Med Perf/Med Pot)";
            case INCONSISTENT -> "Inconsistent (Low Perf/Med Pot)";
            case SOLID_PERFORMER -> "Solid Performer (High Perf/Low Pot)";
            case AVERAGE_PERFORMER -> "Average Performer (Med Perf/Low Pot)";
            case UNDERPERFORMER -> "Underperformer (Low Perf/Low Pot)";
        };
    }

    private String generateCampaignCode(Integer year) {
        long count = campaignRepository.count() + 1;
        return String.format("TR-%d-%03d", year, count);
    }

    private String generateSessionCode(String campaignCode) {
        long count = sessionRepository.count() + 1;
        return String.format("%s-CAL-%03d", campaignCode, count);
    }

    private String generatePoolCode(String poolType) {
        long count = poolRepository.count() + 1;
        String prefix = poolType.substring(0, Math.min(3, poolType.length())).toUpperCase();
        return String.format("POOL-%s-%03d", prefix, count);
    }

    // ==================== DTO MAPPERS ====================

    private TalentReviewCampaignDTO mapToCampaignDTO(TalentReviewCampaign campaign) {
        long total = campaignRepository.countAssessmentsByCampaign(campaign.getId());
        long completed = campaignRepository.countAssessmentsByCampaignAndStatus(
                campaign.getId(), TalentAssessment.AssessmentStatus.SUBMITTED);

        return TalentReviewCampaignDTO.builder()
                .id(campaign.getId())
                .campaignCode(campaign.getCampaignCode())
                .name(campaign.getName())
                .description(campaign.getDescription())
                .year(campaign.getYear())
                .periodType(campaign.getPeriodType().name())
                .startDate(campaign.getStartDate())
                .endDate(campaign.getEndDate())
                .assessmentStartDate(campaign.getAssessmentStartDate())
                .assessmentEndDate(campaign.getAssessmentEndDate())
                .calibrationStartDate(campaign.getCalibrationStartDate())
                .calibrationEndDate(campaign.getCalibrationEndDate())
                .status(campaign.getStatus().name())
                .organizationId(campaign.getOrganizationId())
                .includedDepartments(campaign.getIncludedDepartments())
                .minTenureMonths(campaign.getMinTenureMonths())
                .includeManagers(campaign.getIncludeManagers())
                .includeNonManagers(campaign.getIncludeNonManagers())
                .totalEmployees((int) total)
                .assessmentsCompleted((int) completed)
                .assessmentsPending((int) (total - completed))
                .createdAt(campaign.getCreatedAt())
                .updatedAt(campaign.getUpdatedAt())
                .build();
    }

    private TalentAssessmentDTO mapToAssessmentDTO(TalentAssessment assessment) {
        List<AssessmentCriteriaDTO> criteria = criteriaRepository.findByAssessmentId(assessment.getId()).stream()
                .map(c -> AssessmentCriteriaDTO.builder()
                        .id(c.getId())
                        .criteriaName(c.getCriteriaName())
                        .criteriaType(c.getCriteriaType().name())
                        .score(c.getScore())
                        .maxScore(c.getMaxScore())
                        .weight(c.getWeight())
                        .comments(c.getComments())
                        .build())
                .collect(Collectors.toList());

        return TalentAssessmentDTO.builder()
                .id(assessment.getId())
                .campaignId(assessment.getCampaign().getId())
                .campaignName(assessment.getCampaign().getName())
                .employeeId(assessment.getEmployeeId())
                .assessorId(assessment.getAssessorId())
                .performanceRating(assessment.getPerformanceRating() != null ? assessment.getPerformanceRating().name() : null)
                .performanceScore(assessment.getPerformanceScore())
                .performanceJustification(assessment.getPerformanceJustification())
                .potentialRating(assessment.getPotentialRating() != null ? assessment.getPotentialRating().name() : null)
                .potentialScore(assessment.getPotentialScore())
                .potentialJustification(assessment.getPotentialJustification())
                .nineBoxPosition(assessment.getNineBoxPosition() != null ? assessment.getNineBoxPosition().name() : null)
                .talentClassification(assessment.getTalentClassification() != null ? assessment.getTalentClassification().name() : null)
                .retentionRisk(assessment.getRetentionRisk() != null ? assessment.getRetentionRisk().name() : null)
                .flightRiskFactors(assessment.getFlightRiskFactors())
                .developmentFocus(assessment.getDevelopmentFocus() != null ? assessment.getDevelopmentFocus().name() : null)
                .developmentRecommendations(assessment.getDevelopmentRecommendations())
                .promotionReadiness(assessment.getPromotionReadiness() != null ? assessment.getPromotionReadiness().name() : null)
                .targetRole(assessment.getTargetRole())
                .targetTimelineMonths(assessment.getTargetTimelineMonths())
                .status(assessment.getStatus().name())
                .submittedAt(assessment.getSubmittedAt())
                .calibrated(assessment.getCalibrated())
                .calibratedAt(assessment.getCalibratedAt())
                .calibratedBy(assessment.getCalibratedBy())
                .originalPerformanceRating(assessment.getOriginalPerformanceRating() != null ? assessment.getOriginalPerformanceRating().name() : null)
                .originalPotentialRating(assessment.getOriginalPotentialRating() != null ? assessment.getOriginalPotentialRating().name() : null)
                .originalNineBoxPosition(assessment.getOriginalNineBoxPosition() != null ? assessment.getOriginalNineBoxPosition().name() : null)
                .calibrationNotes(assessment.getCalibrationNotes())
                .strengths(assessment.getStrengths())
                .areasForImprovement(assessment.getAreasForImprovement())
                .managerComments(assessment.getManagerComments())
                .criteria(criteria)
                .createdAt(assessment.getCreatedAt())
                .updatedAt(assessment.getUpdatedAt())
                .build();
    }

    private CalibrationSessionDTO mapToSessionDTO(CalibrationSession session) {
        List<CalibrationChangeDTO> changes = changeRepository.findBySessionId(session.getId()).stream()
                .map(c -> CalibrationChangeDTO.builder()
                        .id(c.getId())
                        .employeeId(c.getEmployeeId())
                        .originalPerformance(c.getOriginalPerformance() != null ? c.getOriginalPerformance().name() : null)
                        .calibratedPerformance(c.getCalibratedPerformance() != null ? c.getCalibratedPerformance().name() : null)
                        .originalPotential(c.getOriginalPotential() != null ? c.getOriginalPotential().name() : null)
                        .calibratedPotential(c.getCalibratedPotential() != null ? c.getCalibratedPotential().name() : null)
                        .originalNineBox(c.getOriginalNineBox() != null ? c.getOriginalNineBox().name() : null)
                        .calibratedNineBox(c.getCalibratedNineBox() != null ? c.getCalibratedNineBox().name() : null)
                        .justification(c.getJustification())
                        .changedBy(c.getChangedBy())
                        .changedAt(c.getChangedAt())
                        .build())
                .collect(Collectors.toList());

        return CalibrationSessionDTO.builder()
                .id(session.getId())
                .campaignId(session.getCampaign().getId())
                .campaignName(session.getCampaign().getName())
                .sessionCode(session.getSessionCode())
                .name(session.getName())
                .description(session.getDescription())
                .scheduledDate(session.getScheduledDate())
                .actualStart(session.getActualStart())
                .actualEnd(session.getActualEnd())
                .facilitatorId(session.getFacilitatorId())
                .participantIds(session.getParticipantIds())
                .departmentId(session.getDepartmentId())
                .location(session.getLocation())
                .virtualLink(session.getVirtualLink())
                .status(session.getStatus().name())
                .meetingNotes(session.getMeetingNotes())
                .decisionsSummary(session.getDecisionsSummary())
                .employeesDiscussed(session.getEmployeesDiscussed())
                .employeesCalibratedCount(session.getEmployeesCalibratedCount())
                .changes(changes)
                .createdAt(session.getCreatedAt())
                .build();
    }

    private SuccessionPlanDTO mapToSuccessionPlanDTO(SuccessionPlan plan) {
        List<SuccessionCandidateDTO> candidates = candidateRepository.findActiveCandidatesByPlan(plan.getId()).stream()
                .map(this::mapToCandidateDTO)
                .collect(Collectors.toList());

        long readyNow = candidates.stream()
                .filter(c -> "READY_NOW".equals(c.getReadiness()))
                .count();

        return SuccessionPlanDTO.builder()
                .id(plan.getId())
                .positionId(plan.getPositionId())
                .positionTitle(plan.getPositionTitle())
                .incumbentId(plan.getIncumbentId())
                .departmentId(plan.getDepartmentId())
                .criticality(plan.getCriticality().name())
                .riskLevel(plan.getRiskLevel() != null ? plan.getRiskLevel().name() : null)
                .riskFactors(plan.getRiskFactors())
                .expectedVacancyDate(plan.getExpectedVacancyDate())
                .vacancyReason(plan.getVacancyReason())
                .status(plan.getStatus().name())
                .notes(plan.getNotes())
                .lastReviewedAt(plan.getLastReviewedAt())
                .lastReviewedBy(plan.getLastReviewedBy())
                .candidates(candidates)
                .candidateCount(candidates.size())
                .readyNowCount((int) readyNow)
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .build();
    }

    private SuccessionCandidateDTO mapToCandidateDTO(SuccessionCandidate candidate) {
        return SuccessionCandidateDTO.builder()
                .id(candidate.getId())
                .planId(candidate.getPlan().getId())
                .candidateId(candidate.getCandidateId())
                .priority(candidate.getPriority())
                .readiness(candidate.getReadiness().name())
                .readinessScore(candidate.getReadinessScore())
                .competencyMatchScore(candidate.getCompetencyMatchScore())
                .experienceMatchScore(candidate.getExperienceMatchScore())
                .competencyGaps(candidate.getCompetencyGaps())
                .developmentActions(candidate.getDevelopmentActions())
                .strengths(candidate.getStrengths())
                .developmentNeeds(candidate.getDevelopmentNeeds())
                .riskFactors(candidate.getRiskFactors())
                .interestLevel(candidate.getInterestLevel() != null ? candidate.getInterestLevel().name() : null)
                .mobilityConstraints(candidate.getMobilityConstraints())
                .mentorId(candidate.getMentorId())
                .status(candidate.getStatus().name())
                .assessmentDate(candidate.getAssessmentDate())
                .notes(candidate.getNotes())
                .build();
    }

    private TalentPoolDTO mapToPoolDTO(TalentPool pool) {
        List<TalentPoolMemberDTO> members = memberRepository.findActiveMembersByPool(pool.getId()).stream()
                .map(this::mapToMemberDTO)
                .collect(Collectors.toList());

        return TalentPoolDTO.builder()
                .id(pool.getId())
                .poolCode(pool.getPoolCode())
                .name(pool.getName())
                .description(pool.getDescription())
                .poolType(pool.getPoolType().name())
                .eligibilityCriteria(pool.getEligibilityCriteria())
                .targetSize(pool.getTargetSize())
                .currentSize(pool.getCurrentSize())
                .organizationId(pool.getOrganizationId())
                .ownerId(pool.getOwnerId())
                .status(pool.getStatus().name())
                .members(members)
                .createdAt(pool.getCreatedAt())
                .updatedAt(pool.getUpdatedAt())
                .build();
    }

    private TalentPoolMemberDTO mapToMemberDTO(TalentPoolMember member) {
        return TalentPoolMemberDTO.builder()
                .id(member.getId())
                .poolId(member.getPool().getId())
                .employeeId(member.getEmployeeId())
                .addedDate(member.getAddedDate())
                .addedBy(member.getAddedBy())
                .nominationReason(member.getNominationReason())
                .status(member.getStatus().name())
                .exitDate(member.getExitDate())
                .exitReason(member.getExitReason())
                .developmentPlan(member.getDevelopmentPlan())
                .notes(member.getNotes())
                .build();
    }

    // ==================== POOL MEMBER MANAGEMENT ====================

    public List<TalentPoolMemberDTO> getMembershipsByEmployee(UUID employeeId) {
        return memberRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapMemberToDTO)
                .collect(Collectors.toList());
    }

    public TalentPoolMemberDTO updatePoolMember(UUID memberId, UpdatePoolMemberRequest request) {
        TalentPoolMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentPoolMember", "id", memberId));
        if (request.getStatus() != null) member.setStatus(TalentPoolMember.MemberStatus.valueOf(request.getStatus()));
        if (request.getDevelopmentPlan() != null) member.setDevelopmentPlan(request.getDevelopmentPlan());
        if (request.getNotes() != null) member.setNotes(request.getNotes());
        return mapMemberToDTO(memberRepository.save(member));
    }

    public TalentPoolMemberDTO graduateMember(UUID memberId) {
        TalentPoolMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentPoolMember", "id", memberId));
        member.setStatus(TalentPoolMember.MemberStatus.GRADUATED);
        member.setExitDate(LocalDate.now());
        return mapMemberToDTO(memberRepository.save(member));
    }

    public void removePoolMember(UUID memberId) {
        memberRepository.deleteById(memberId);
    }

    public Page<TalentPoolDTO> getAllTalentPools(Pageable pageable) {
        return poolRepository.findAll(pageable).map(this::mapPoolToDTO);
    }

    public List<TalentPoolDTO> getTalentPoolsByType(String poolType) {
        return poolRepository.findByPoolType(TalentPool.PoolType.valueOf(poolType)).stream()
                .map(this::mapPoolToDTO)
                .collect(Collectors.toList());
    }

    public TalentPoolDTO updateTalentPool(UUID poolId, UpdateTalentPoolRequest request) {
        TalentPool pool = poolRepository.findById(poolId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentPool", "id", poolId));
        if (request.getName() != null) pool.setName(request.getName());
        if (request.getDescription() != null) pool.setDescription(request.getDescription());
        if (request.getPoolType() != null) pool.setPoolType(TalentPool.PoolType.valueOf(request.getPoolType()));
        if (request.getStatus() != null) pool.setStatus(TalentPool.PoolStatus.valueOf(request.getStatus()));
        if (request.getIsActive() != null) {
            pool.setStatus(request.getIsActive() ? TalentPool.PoolStatus.ACTIVE : TalentPool.PoolStatus.INACTIVE);
        }
        return mapPoolToDTO(poolRepository.save(pool));
    }

    public void deleteTalentPool(UUID poolId) {
        poolRepository.deleteById(poolId);
    }

    public TalentPoolMemberDTO addPoolMember(UUID poolId, AddPoolMemberRequest request) {
        return addPoolMember(poolId, null, request);
    }

    public List<TalentPoolMemberDTO> getMembersByPool(UUID poolId) {
        return memberRepository.findByPoolId(poolId).stream()
                .map(this::mapMemberToDTO)
                .collect(Collectors.toList());
    }

    // ==================== DASHBOARDS AND ANALYTICS ====================

    public ManagerReviewDashboardDTO getManagerDashboard(UUID managerId, UUID campaignId) {
        return ManagerReviewDashboardDTO.builder()
                .managerId(managerId)
                .totalDirectReports(0)
                .pendingAssessments(0)
                .completedAssessments(0)
                .build();
    }

    public HRAnalyticsDashboardDTO getHRAnalyticsDashboard(UUID organizationId) {
        return HRAnalyticsDashboardDTO.builder()
                .totalEmployees(0)
                .totalAssessments(0)
                .pendingCalibrations(0)
                .activeCampaigns(0)
                .build();
    }

    public List<NineBoxTrendDTO> getNineBoxTrends(int months) {
        return List.of(NineBoxTrendDTO.builder()
                .periods(List.of())
                .boxTrends(Map.of())
                .movementRates(Map.of())
                .build());
    }

    public RetentionRiskAnalysisDTO getRetentionRiskAnalysis(UUID organizationId) {
        return RetentionRiskAnalysisDTO.builder()
                .totalAtRisk(0)
                .highRisk(0)
                .mediumRisk(0)
                .lowRisk(0)
                .build();
    }

    public CampaignReportDTO generateCampaignReport(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));
        return CampaignReportDTO.builder()
                .campaign(mapCampaignToDTO(campaign))
                .totalParticipants(0)
                .completedAssessments(0)
                .completionRate(0.0)
                .build();
    }

    public SuccessionPlanReportDTO generateSuccessionPlanReport(UUID organizationId) {
        return SuccessionPlanReportDTO.builder()
                .totalPlans(0)
                .coveredPositions(0)
                .uncoveredPositions(0)
                .build();
    }

    public TalentPoolReportDTO generateTalentPoolReport(UUID organizationId) {
        return TalentPoolReportDTO.builder()
                .totalPools(0)
                .totalMembers(0)
                .build();
    }

    // ==================== CANDIDATE MANAGEMENT ====================

    public SuccessionCandidateDTO addCandidate(UUID planId, AddCandidateRequest request) {
        SuccessionPlan plan = successionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionPlan", "id", planId));

        if (candidateRepository.existsByPlanIdAndCandidateId(planId, request.getCandidateId())) {
            throw new BusinessRuleException("Candidate already exists in this succession plan");
        }

        SuccessionCandidate candidate = SuccessionCandidate.builder()
                .plan(plan)
                .candidateId(request.getCandidateId())
                .priority(request.getPriority() != null ? request.getPriority() : 1)
                .readiness(SuccessionCandidate.Readiness.valueOf(request.getReadiness()))
                .developmentActions(request.getDevelopmentActions())
                .strengths(request.getStrengths() != null ? String.join(", ", request.getStrengths()) : null)
                .developmentNeeds(request.getDevelopmentNeeds() != null ? String.join(", ", request.getDevelopmentNeeds()) : null)
                .notes(request.getNotes())
                .status(SuccessionCandidate.CandidateStatus.ACTIVE)
                .assessmentDate(LocalDate.now())
                .build();

        candidate = candidateRepository.save(candidate);
        log.info("Added candidate {} to succession plan {}", request.getCandidateId(), planId);
        return mapToCandidateDTO(candidate);
    }

    public List<SuccessionCandidateDTO> getCandidatesByPlan(UUID planId) {
        return candidateRepository.findByPlanId(planId).stream()
                .map(this::mapToCandidateDTO)
                .collect(Collectors.toList());
    }

    public List<SuccessionCandidateDTO> getCandidaciesByEmployee(UUID employeeId) {
        return candidateRepository.findByCandidateId(employeeId).stream()
                .map(this::mapToCandidateDTO)
                .collect(Collectors.toList());
    }

    public SuccessionCandidateDTO updateCandidate(UUID candidateId, UpdateCandidateRequest request) {
        SuccessionCandidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionCandidate", "id", candidateId));

        if (request.getPriority() != null) candidate.setPriority(request.getPriority());
        if (request.getReadiness() != null) candidate.setReadiness(SuccessionCandidate.Readiness.valueOf(request.getReadiness()));
        if (request.getDevelopmentActions() != null) candidate.setDevelopmentActions(request.getDevelopmentActions());
        if (request.getStrengths() != null) candidate.setStrengths(String.join(", ", request.getStrengths()));
        if (request.getDevelopmentNeeds() != null) candidate.setDevelopmentNeeds(String.join(", ", request.getDevelopmentNeeds()));
        if (request.getNotes() != null) candidate.setNotes(request.getNotes());
        if (request.getStatus() != null) candidate.setStatus(SuccessionCandidate.CandidateStatus.valueOf(request.getStatus()));

        return mapToCandidateDTO(candidateRepository.save(candidate));
    }

    public SuccessionCandidateDTO promoteCandidate(UUID candidateId) {
        SuccessionCandidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionCandidate", "id", candidateId));

        candidate.setStatus(SuccessionCandidate.CandidateStatus.PROMOTED);
        return mapToCandidateDTO(candidateRepository.save(candidate));
    }

    public void removeCandidate(UUID candidateId) {
        candidateRepository.deleteById(candidateId);
    }

    public TalentPoolDTO createTalentPool(CreateTalentPoolRequest request) {
        return createTalentPool(null, request);
    }

    public TalentPoolDTO getTalentPoolById(UUID poolId) {
        TalentPool pool = poolRepository.findById(poolId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentPool", "id", poolId));
        return mapToPoolDTO(pool);
    }

    // ==================== ALIAS MAPPER METHODS ====================

    private TalentPoolMemberDTO mapMemberToDTO(TalentPoolMember member) {
        return mapToMemberDTO(member);
    }

    private TalentPoolDTO mapPoolToDTO(TalentPool pool) {
        return mapToPoolDTO(pool);
    }

    private TalentReviewCampaignDTO mapCampaignToDTO(TalentReviewCampaign campaign) {
        return mapToCampaignDTO(campaign);
    }

    // ==================== ALIAS METHODS FOR CONTROLLER ====================

    public TalentReviewCampaignDTO getCampaignById(UUID campaignId) {
        return getCampaign(campaignId);
    }

    public Page<TalentReviewCampaignDTO> getAllCampaigns(Pageable pageable) {
        return campaignRepository.findAll(pageable)
                .map(this::mapToCampaignDTO);
    }

    public TalentReviewCampaignDTO openAssessmentPhase(UUID campaignId) {
        TalentReviewCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentReviewCampaign", "id", campaignId));
        campaign.setStatus(TalentReviewCampaign.CampaignStatus.ASSESSMENT_OPEN);
        campaign.setAssessmentStartDate(LocalDate.now());
        return mapToCampaignDTO(campaignRepository.save(campaign));
    }

    public TalentReviewCampaignDTO closeAssessmentPhase(UUID campaignId) {
        return closeAssessments(campaignId);
    }

    public TalentReviewCampaignDTO startCalibrationPhase(UUID campaignId) {
        return startCalibration(campaignId);
    }

    public void deleteCampaign(UUID campaignId) {
        campaignRepository.deleteById(campaignId);
    }

    public TalentAssessmentDTO createAssessment(CreateAssessmentRequest request) {
        return createAssessment(null, request);
    }

    public TalentAssessmentDTO getAssessmentById(UUID assessmentId) {
        return getAssessment(assessmentId);
    }

    public Page<TalentAssessmentDTO> getAssessmentsByCampaign(UUID campaignId, Pageable pageable) {
        return getCampaignAssessments(campaignId, pageable);
    }

    public List<TalentAssessmentDTO> getAssessmentsByEmployee(UUID employeeId) {
        return getEmployeeAssessments(employeeId);
    }

    public List<TalentAssessmentDTO> getTeamAssessments(UUID managerId, UUID campaignId) {
        return assessmentRepository.findByAssessorId(managerId).stream()
                .filter(a -> a.getCampaign().getId().equals(campaignId))
                .map(this::mapToAssessmentDTO)
                .collect(Collectors.toList());
    }

    public TalentAssessmentDTO finalizeAssessment(UUID assessmentId) {
        TalentAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentAssessment", "id", assessmentId));
        assessment.setStatus(TalentAssessment.AssessmentStatus.FINALIZED);
        return mapToAssessmentDTO(assessmentRepository.save(assessment));
    }

    public void deleteAssessment(UUID assessmentId) {
        assessmentRepository.deleteById(assessmentId);
    }

    public NineBoxMatrixDTO getNineBoxByDepartment(UUID campaignId, UUID departmentId) {
        return getNineBoxMatrix(campaignId);
    }

    public List<NineBoxPositionInfo> getNineBoxPositionDefinitions() {
        return Arrays.asList(
            NineBoxPositionInfo.builder().performanceRating(1).potentialRating(1).boxLabel("Low Performer").boxDescription("Low potential, low performance").build(),
            NineBoxPositionInfo.builder().performanceRating(1).potentialRating(2).boxLabel("Inconsistent Player").boxDescription("Low potential, moderate performance").build(),
            NineBoxPositionInfo.builder().performanceRating(1).potentialRating(3).boxLabel("Solid Performer").boxDescription("Low potential, high performance").build(),
            NineBoxPositionInfo.builder().performanceRating(2).potentialRating(1).boxLabel("Dilemma").boxDescription("Moderate potential, low performance").build(),
            NineBoxPositionInfo.builder().performanceRating(2).potentialRating(2).boxLabel("Core Employee").boxDescription("Moderate potential, moderate performance").build(),
            NineBoxPositionInfo.builder().performanceRating(2).potentialRating(3).boxLabel("High Professional").boxDescription("Moderate potential, high performance").build(),
            NineBoxPositionInfo.builder().performanceRating(3).potentialRating(1).boxLabel("Enigma").boxDescription("High potential, low performance").build(),
            NineBoxPositionInfo.builder().performanceRating(3).potentialRating(2).boxLabel("Growth Employee").boxDescription("High potential, moderate performance").build(),
            NineBoxPositionInfo.builder().performanceRating(3).potentialRating(3).boxLabel("Star").boxDescription("High potential, high performance").build()
        );
    }

    public AssessmentCriteriaDTO addCriteria(UUID assessmentId, CreateCriteriaRequest request) {
        TalentAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentAssessment", "id", assessmentId));
        AssessmentCriteria criteria = AssessmentCriteria.builder()
                .assessment(assessment)
                .criteriaName(request.getCriteriaName())
                .score(request.getScore())
                .weight(request.getWeight())
                .comments(request.getComments())
                .build();
        return mapToCriteriaDTO(criteriaRepository.save(criteria));
    }

    public List<AssessmentCriteriaDTO> getCriteriaByAssessment(UUID assessmentId) {
        return criteriaRepository.findByAssessmentId(assessmentId).stream()
                .map(this::mapToCriteriaDTO)
                .collect(Collectors.toList());
    }

    public AssessmentCriteriaDTO updateCriteria(UUID criteriaId, UpdateCriteriaRequest request) {
        AssessmentCriteria criteria = criteriaRepository.findById(criteriaId)
                .orElseThrow(() -> new ResourceNotFoundException("AssessmentCriteria", "id", criteriaId));
        if (request.getScore() != null) criteria.setScore(request.getScore());
        if (request.getWeight() != null) criteria.setWeight(request.getWeight());
        if (request.getComments() != null) criteria.setComments(request.getComments());
        return mapToCriteriaDTO(criteriaRepository.save(criteria));
    }

    public void deleteCriteria(UUID criteriaId) {
        criteriaRepository.deleteById(criteriaId);
    }

    public CalibrationSessionDTO getCalibrationSessionById(UUID sessionId) {
        CalibrationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("CalibrationSession", "id", sessionId));
        return mapToSessionDTO(session);
    }

    public List<CalibrationSessionDTO> getCalibrationSessionsByCampaign(UUID campaignId) {
        return getCampaignSessions(campaignId);
    }

    public CalibrationSessionDTO updateCalibrationSession(UUID sessionId, UpdateCalibrationSessionRequest request) {
        CalibrationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("CalibrationSession", "id", sessionId));
        if (request.getScheduledDate() != null) session.setScheduledDate(request.getScheduledDate());
        if (request.getParticipantIds() != null) session.setParticipantIds(request.getParticipantIds());
        if (request.getNotes() != null) session.setMeetingNotes(request.getNotes());
        return mapToSessionDTO(sessionRepository.save(session));
    }

    public CalibrationSessionDTO startCalibrationSession(UUID sessionId) {
        return startSession(sessionId);
    }

    public CalibrationSessionDTO completeCalibrationSession(UUID sessionId) {
        return completeSession(sessionId, null, null);
    }

    public void deleteCalibrationSession(UUID sessionId) {
        sessionRepository.deleteById(sessionId);
    }

    public CalibrationChangeDTO recordCalibrationChange(CreateCalibrationChangeRequest request) {
        CalibrationSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("CalibrationSession", "id", request.getSessionId()));
        TalentAssessment assessment = assessmentRepository.findById(request.getAssessmentId())
                .orElseThrow(() -> new ResourceNotFoundException("TalentAssessment", "id", request.getAssessmentId()));

        CalibrationChange change = CalibrationChange.builder()
                .session(session)
                .assessment(assessment)
                .employeeId(assessment.getEmployeeId())
                .changedBy(request.getChangedBy())
                .justification(request.getJustification())
                .changedAt(LocalDateTime.now())
                .build();
        return mapToChangeDTO(changeRepository.save(change));
    }

    public List<CalibrationChangeDTO> getSessionChanges(UUID sessionId) {
        return changeRepository.findBySessionId(sessionId).stream()
                .map(this::mapToChangeDTO)
                .collect(Collectors.toList());
    }

    public List<CalibrationChangeDTO> getAssessmentChanges(UUID assessmentId) {
        return changeRepository.findByAssessmentId(assessmentId).stream()
                .map(this::mapToChangeDTO)
                .collect(Collectors.toList());
    }

    public SuccessionPlanDTO getSuccessionPlanById(UUID planId) {
        return getSuccessionPlan(planId);
    }

    public Page<SuccessionPlanDTO> getAllSuccessionPlans(Pageable pageable) {
        return successionPlanRepository.findAll(pageable)
                .map(this::mapToSuccessionPlanDTO);
    }

    public SuccessionPlanDTO updateSuccessionPlan(UUID planId, UpdateSuccessionPlanRequest request) {
        SuccessionPlan plan = successionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionPlan", "id", planId));
        if (request.getRiskLevel() != null) plan.setRiskLevel(SuccessionPlan.RiskLevel.valueOf(request.getRiskLevel()));
        if (request.getStatus() != null) plan.setStatus(SuccessionPlan.PlanStatus.valueOf(request.getStatus()));
        if (request.getNotes() != null) plan.setNotes(request.getNotes());
        return mapToSuccessionPlanDTO(successionPlanRepository.save(plan));
    }

    public void deleteSuccessionPlan(UUID planId) {
        successionPlanRepository.deleteById(planId);
    }

    public SuccessionCandidateDTO getCandidateById(UUID candidateId) {
        SuccessionCandidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionCandidate", "id", candidateId));
        return mapToCandidateDTO(candidate);
    }

    public TalentPoolMemberDTO addMemberToPool(UUID poolId, AddPoolMemberRequest request) {
        TalentPool pool = poolRepository.findById(poolId)
                .orElseThrow(() -> new ResourceNotFoundException("TalentPool", "id", poolId));
        TalentPoolMember member = TalentPoolMember.builder()
                .pool(pool)
                .employeeId(request.getEmployeeId())
                .addedBy(request.getAddedBy())
                .nominationReason(request.getNominationReason())
                .status(TalentPoolMember.MemberStatus.ACTIVE)
                .build();
        return mapToMemberDTO(memberRepository.save(member));
    }

    private AssessmentCriteriaDTO mapToCriteriaDTO(AssessmentCriteria criteria) {
        return AssessmentCriteriaDTO.builder()
                .id(criteria.getId())
                .assessmentId(criteria.getAssessment().getId())
                .criteriaName(criteria.getCriteriaName())
                .score(criteria.getScore())
                .weight(criteria.getWeight())
                .comments(criteria.getComments())
                .build();
    }

    private CalibrationChangeDTO mapToChangeDTO(CalibrationChange change) {
        return CalibrationChangeDTO.builder()
                .id(change.getId())
                .sessionId(change.getSession().getId())
                .assessmentId(change.getAssessment().getId())
                .employeeId(change.getEmployeeId())
                .changedBy(change.getChangedBy())
                .justification(change.getJustification())
                .changedAt(change.getChangedAt())
                .build();
    }

    public List<CalibrationChangeDTO> getChangesBySession(UUID sessionId) {
        return getSessionChanges(sessionId);
    }

    public List<CalibrationChangeDTO> getCalibrationHistoryByAssessment(UUID assessmentId) {
        return getAssessmentChanges(assessmentId);
    }

    public List<SuccessionPlanDTO> getAtRiskSuccessionPlans() {
        return successionPlanRepository.findByRiskLevel(SuccessionPlan.RiskLevel.HIGH).stream()
                .map(this::mapToSuccessionPlanDTO)
                .collect(Collectors.toList());
    }

    public SuccessionPlanDTO getSuccessionPlanByPosition(UUID positionId) {
        return successionPlanRepository.findByPositionId(positionId)
                .map(this::mapToSuccessionPlanDTO)
                .orElseThrow(() -> new ResourceNotFoundException("SuccessionPlan", "positionId", positionId));
    }
}
