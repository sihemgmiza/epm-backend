package com.epm.evaluation.service;

import com.epm.common.exception.EpmException;
import com.epm.evaluation.dto.*;
import com.epm.evaluation.entity.*;
import com.epm.evaluation.enums.EvaluationStatus;
import com.epm.evaluation.repository.IndividualEvaluationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service principal pour l'évaluation individuelle des compétences
 * Epic 16 - Évaluation Matrice Individuelle
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final IndividualEvaluationRepository evaluationRepository;
    private final EvaluationNotificationService notificationService;
    // TODO: Inject CareerLadderClient, CompetencyClient, EmployeeClient

    private static final int DEFAULT_SELF_EVAL_DAYS = 7;
    private static final int DEFAULT_MGR_EVAL_DAYS = 7;
    private static final int SIGNIFICANT_GAP_THRESHOLD = 2; // RG-COMP-03

    /**
     * Initier une nouvelle évaluation
     * US-EMI-001: Workflow bipartite Manager ↔ Collaborateur
     * RG-EMI-01: Une évaluation ne peut être lancée que si le collaborateur est sur un Career Ladder
     * RG-EMI-02: Une seule évaluation peut être en cours à la fois
     */
    @Transactional
    public EvaluationResponse initiateEvaluation(InitiateEvaluationRequest request, UUID managerId, String managerName) {
        log.info("Initiating evaluation for employee: {}", request.getEmployeeId());

        // RG-EMI-02: Vérifier qu'il n'y a pas d'évaluation en cours
        evaluationRepository.findActiveEvaluationForEmployee(request.getEmployeeId())
            .ifPresent(e -> {
                throw EpmException.conflict("An evaluation is already in progress for this employee");
            });

        // TODO: Verify employee exists and has a career ladder (RG-EMI-01)
        // TODO: Load employee details, ladder details, competencies from ladder step

        int selfEvalDays = request.getSelfEvalDeadlineDays() != null ? 
                          request.getSelfEvalDeadlineDays() : DEFAULT_SELF_EVAL_DAYS;
        int mgrEvalDays = request.getMgrEvalDeadlineDays() != null ? 
                         request.getMgrEvalDeadlineDays() : DEFAULT_MGR_EVAL_DAYS;

        IndividualEvaluation evaluation = IndividualEvaluation.builder()
            .employeeId(request.getEmployeeId())
            .employeeName("Employee Name") // TODO: Get from employee service
            .managerId(managerId)
            .managerName(managerName)
            .ladderStepId(request.getLadderStepId())
            .status(EvaluationStatus.SELF_EVAL_PENDING)
            .selfEvalDeadline(LocalDateTime.now().plusDays(selfEvalDays))
            .mgrEvalDeadline(LocalDateTime.now().plusDays(selfEvalDays + mgrEvalDays))
            .build();

        // TODO: Load competencies from ladder step and create EvaluationDetail entries
        // For now, create mock details
        createMockEvaluationDetails(evaluation);

        evaluation = evaluationRepository.save(evaluation);

        // Send notification to employee
        notificationService.notifyEmployeeEvaluationStarted(evaluation);

        log.info("Evaluation initiated with code: {}", evaluation.getEvaluationCode());
        return mapToResponse(evaluation);
    }

    /**
     * Soumettre l'auto-évaluation
     * US-EMI-002: Auto-évaluation compétences vs ladder
     * RG-EMI-03: Le collaborateur ne peut modifier son auto-évaluation après soumission
     */
    @Transactional
    public EvaluationResponse submitSelfEvaluation(UUID evaluationId, SubmitSelfEvalRequest request, UUID employeeId) {
        log.info("Submitting self-evaluation for evaluation: {}", evaluationId);

        IndividualEvaluation evaluation = getEvaluationOrThrow(evaluationId);

        // Verify status
        if (evaluation.getStatus() != EvaluationStatus.SELF_EVAL_PENDING) {
            throw EpmException.badRequest("Evaluation is not in self-evaluation phase");
        }

        // Verify it's the right employee
        if (!evaluation.getEmployeeId().equals(employeeId)) {
            throw EpmException.forbidden("You are not authorized to submit this self-evaluation");
        }

        // Apply self-evaluation levels
        Map<UUID, SkillEvaluation> evalMap = request.getEvaluations().stream()
            .collect(Collectors.toMap(SkillEvaluation::getCompetencyId, e -> e));

        for (EvaluationDetail detail : evaluation.getDetails()) {
            SkillEvaluation skillEval = evalMap.get(detail.getCompetencyId());
            if (skillEval != null) {
                detail.setSelfLevel(skillEval.getLevel());
                detail.setSelfComment(skillEval.getComment());
                detail.setSelfEvaluatedAt(LocalDateTime.now());
            } else if (detail.isMandatory()) {
                // RG-EMI-04: Les compétences obligatoires doivent être évaluées
                throw EpmException.badRequest("Mandatory competency not evaluated: " + detail.getCompetencyName());
            }
        }

        evaluation.setSelfEvalComment(request.getComment());
        evaluation.setSelfEvalSubmittedAt(LocalDateTime.now());
        evaluation.setStatus(EvaluationStatus.MGR_EVAL_PENDING);

        evaluation = evaluationRepository.save(evaluation);

        // Notify manager
        notificationService.notifyManagerSelfEvalCompleted(evaluation);

        log.info("Self-evaluation submitted for evaluation: {}", evaluation.getEvaluationCode());
        return mapToResponse(evaluation);
    }

    /**
     * Soumettre l'évaluation manager
     * US-EMI-003: Évaluation manager vs ladder
     */
    @Transactional
    public EvaluationResponse submitManagerEvaluation(UUID evaluationId, SubmitManagerEvalRequest request, UUID managerId) {
        log.info("Submitting manager evaluation for evaluation: {}", evaluationId);

        IndividualEvaluation evaluation = getEvaluationOrThrow(evaluationId);

        // Verify status
        if (evaluation.getStatus() != EvaluationStatus.MGR_EVAL_PENDING) {
            throw EpmException.badRequest("Evaluation is not in manager evaluation phase");
        }

        // Verify it's the right manager
        if (!evaluation.getManagerId().equals(managerId)) {
            throw EpmException.forbidden("You are not authorized to submit this manager evaluation");
        }

        // Apply manager evaluation levels
        Map<UUID, SkillEvaluation> evalMap = request.getEvaluations().stream()
            .collect(Collectors.toMap(SkillEvaluation::getCompetencyId, e -> e));

        for (EvaluationDetail detail : evaluation.getDetails()) {
            SkillEvaluation skillEval = evalMap.get(detail.getCompetencyId());
            if (skillEval != null) {
                detail.setManagerLevel(skillEval.getLevel());
                detail.setManagerComment(skillEval.getComment());
                detail.setManagerEvaluatedAt(LocalDateTime.now());
                detail.calculateGap();
            }
        }

        evaluation.setMgrEvalComment(request.getComment());
        evaluation.setMgrEvalSubmittedAt(LocalDateTime.now());
        evaluation.calculateGapStatistics();

        // Check for significant gaps and create alerts
        if (evaluation.isHasSignificantGap()) {
            evaluation.setStatus(EvaluationStatus.ALERT_RH);
            createAlertsForSignificantGaps(evaluation);
        } else {
            evaluation.setStatus(EvaluationStatus.COMPARISON);
        }

        evaluation = evaluationRepository.save(evaluation);

        log.info("Manager evaluation submitted for evaluation: {}", evaluation.getEvaluationCode());
        return mapToResponse(evaluation);
    }

    /**
     * Récupérer la vue de comparaison
     * US-EMI-004: Comparaison auto-éval / manager
     */
    @Transactional(readOnly = true)
    public ComparisonViewResponse getComparisonView(UUID evaluationId) {
        IndividualEvaluation evaluation = getEvaluationOrThrow(evaluationId);

        List<CompetencyComparison> comparisons = evaluation.getDetails().stream()
            .map(this::mapToComparison)
            .collect(Collectors.toList());

        int significantGaps = (int) comparisons.stream()
            .filter(c -> "SIGNIFICANT_GAP".equals(c.getGapIndicator()))
            .count();

        double averageGap = comparisons.stream()
            .filter(c -> c.getGap() != null)
            .mapToInt(CompetencyComparison::getGap)
            .average()
            .orElse(0);

        return ComparisonViewResponse.builder()
            .evaluationId(evaluation.getId())
            .evaluationCode(evaluation.getEvaluationCode())
            .employeeName(evaluation.getEmployeeName())
            .ladderStepName(evaluation.getLadderStepName())
            .comparisons(comparisons)
            .totalCompetencies(comparisons.size())
            .competenciesWithGap((int) comparisons.stream().filter(c -> c.getGap() != null && c.getGap() > 0).count())
            .significantGaps(significantGaps)
            .averageGap(averageGap)
            .radarChart(buildRadarChart(comparisons))
            .build();
    }

    /**
     * Consolider et valider l'évaluation
     * US-EMI-005: Consolidation et validation finale
     * RG-EMI-06: La validation est irréversible
     */
    @Transactional
    public EvaluationResponse consolidateAndValidate(UUID evaluationId, ConsolidateEvaluationRequest request, UUID managerId) {
        log.info("Consolidating evaluation: {}", evaluationId);

        IndividualEvaluation evaluation = getEvaluationOrThrow(evaluationId);

        // Verify status allows consolidation
        if (evaluation.getStatus() != EvaluationStatus.COMPARISON && 
            evaluation.getStatus() != EvaluationStatus.CONSOLIDATION &&
            evaluation.getStatus() != EvaluationStatus.ALERT_RH) {
            throw EpmException.badRequest("Evaluation cannot be consolidated in current status: " + evaluation.getStatus());
        }

        // Verify manager
        if (!evaluation.getManagerId().equals(managerId)) {
            throw EpmException.forbidden("Only the manager can consolidate this evaluation");
        }

        // Apply final levels
        Map<UUID, FinalLevel> finalMap = request.getFinalLevels().stream()
            .collect(Collectors.toMap(FinalLevel::getCompetencyId, f -> f));

        for (EvaluationDetail detail : evaluation.getDetails()) {
            FinalLevel finalLevel = finalMap.get(detail.getCompetencyId());
            if (finalLevel != null) {
                detail.setFinalLevel(finalLevel.getLevel());
                detail.setFinalComment(finalLevel.getComment());
                detail.calculateGapVsExpected();
            } else {
                // Use manager level as default
                detail.setFinalLevel(detail.getManagerLevel());
                detail.calculateGapVsExpected();
            }
        }

        evaluation.setConsolidationComment(request.getComment());
        evaluation.setStatus(EvaluationStatus.VALIDATED);
        evaluation.setValidatedAt(LocalDateTime.now());

        evaluation = evaluationRepository.save(evaluation);

        // TODO: Update employee_skill table with final levels (RG-COMP-04)
        // TODO: Notify employee of validation

        log.info("Evaluation validated: {}", evaluation.getEvaluationCode());
        return mapToResponse(evaluation);
    }

    /**
     * Récupérer l'historique des évaluations d'un collaborateur
     * US-EMI-006: Historique des évaluations individuelles
     */
    @Transactional(readOnly = true)
    public EvaluationHistoryResponse getEmployeeHistory(UUID employeeId) {
        List<IndividualEvaluation> evaluations = evaluationRepository
            .findValidatedEvaluationsForEmployee(employeeId);

        List<EvaluationSummary> summaries = evaluations.stream()
            .map(this::mapToSummary)
            .collect(Collectors.toList());

        // Build skill evolutions
        Map<String, List<SkillEvolution>> skillEvolutions = new HashMap<>();
        for (IndividualEvaluation eval : evaluations) {
            for (EvaluationDetail detail : eval.getDetails()) {
                if (detail.getFinalLevel() != null) {
                    skillEvolutions.computeIfAbsent(detail.getCompetencyName(), k -> new ArrayList<>())
                        .add(SkillEvolution.builder()
                            .date(eval.getValidatedAt())
                            .level(detail.getFinalLevel())
                            .evaluationCode(eval.getEvaluationCode())
                            .build());
                }
            }
        }

        return EvaluationHistoryResponse.builder()
            .employeeId(employeeId)
            .employeeName(evaluations.isEmpty() ? null : evaluations.get(0).getEmployeeName())
            .evaluations(summaries)
            .skillEvolutions(skillEvolutions)
            .build();
    }

    /**
     * Récupérer une évaluation par ID
     */
    @Transactional(readOnly = true)
    public EvaluationResponse getEvaluation(UUID evaluationId) {
        return mapToResponse(getEvaluationOrThrow(evaluationId));
    }

    /**
     * Récupérer les évaluations en attente d'auto-évaluation pour un employé
     */
    @Transactional(readOnly = true)
    public Page<EvaluationResponse> getPendingSelfEvaluationsForEmployee(UUID employeeId, Pageable pageable) {
        return evaluationRepository.findByEmployeeIdAndStatus(employeeId, EvaluationStatus.SELF_EVAL_PENDING, pageable)
            .map(this::mapToResponse);
    }

    /**
     * Récupérer les évaluations en attente d'évaluation manager
     */
    @Transactional(readOnly = true)
    public Page<EvaluationResponse> getPendingManagerEvaluationsFor(UUID managerId, Pageable pageable) {
        return evaluationRepository.findByManagerIdAndStatus(managerId, EvaluationStatus.MGR_EVAL_PENDING, pageable)
            .map(this::mapToResponse);
    }

    /**
     * Récupérer le dashboard des alertes
     * US-EMI-007: Dashboard alertes RH
     */
    @Transactional(readOnly = true)
    public AlertDashboardResponse getAlertsDashboard(UUID departmentId) {
        // TODO: Implement actual alert dashboard retrieval
        return AlertDashboardResponse.builder()
            .totalAlerts(0L)
            .newAlerts(0L)
            .inProgressAlerts(0L)
            .resolvedAlerts(0L)
            .build();
    }

    /**
     * Acquitter une alerte
     */
    @Transactional
    public AlertResponse acknowledgeAlert(UUID alertId, UUID hrbpId, String hrbpName) {
        // TODO: Implement alert repository and lookup
        log.info("Acknowledging alert {} by HRBP {}", alertId, hrbpId);
        return AlertResponse.builder()
            .id(alertId)
            .status(EvaluationAlert.AlertStatus.IN_PROGRESS)
            .hrbpId(hrbpId)
            .hrbpName(hrbpName)
            .build();
    }

    /**
     * Résoudre une alerte
     */
    @Transactional
    public AlertResponse resolveAlert(UUID alertId, ResolveAlertRequest request, UUID hrbpId) {
        // TODO: Implement alert repository and lookup
        log.info("Resolving alert {} by HRBP {}", alertId, hrbpId);
        return AlertResponse.builder()
            .id(alertId)
            .status(EvaluationAlert.AlertStatus.RESOLVED)
            .resolutionComment(request.getComment())
            .build();
    }

    // ==================== ALERT METHODS ====================

    private void createAlertsForSignificantGaps(IndividualEvaluation evaluation) {
        for (EvaluationDetail detail : evaluation.getDetails()) {
            if (detail.hasSignificantGap()) {
                EvaluationAlert alert = EvaluationAlert.builder()
                    .competencyId(detail.getCompetencyId())
                    .competencyName(detail.getCompetencyName())
                    .selfLevel(detail.getSelfLevel())
                    .managerLevel(detail.getManagerLevel())
                    .gap(detail.getGap())
                    .status(EvaluationAlert.AlertStatus.NEW)
                    .build();
                evaluation.addAlert(alert);
                
                // Send alert notification
                notificationService.notifyHRBPSignificantGap(evaluation, alert);
            }
        }
    }

    // ==================== HELPER METHODS ====================

    private IndividualEvaluation getEvaluationOrThrow(UUID evaluationId) {
        return evaluationRepository.findById(evaluationId)
            .orElseThrow(() -> EpmException.notFound("Evaluation", evaluationId));
    }

    private void createMockEvaluationDetails(IndividualEvaluation evaluation) {
        // TODO: Replace with actual ladder step competencies
        List<String[]> mockCompetencies = List.of(
            new String[]{"Java", "HARD", "true"},
            new String[]{"Spring Boot", "HARD", "true"},
            new String[]{"Communication", "SOFT", "false"},
            new String[]{"Leadership", "SOFT", "false"},
            new String[]{"Product Knowledge", "PRODUCT", "true"}
        );

        for (String[] comp : mockCompetencies) {
            EvaluationDetail detail = EvaluationDetail.builder()
                .competencyId(UUID.randomUUID())
                .competencyName(comp[0])
                .competencyCategory(comp[1])
                .mandatory(Boolean.parseBoolean(comp[2]))
                .expectedLevel(3) // Default expected level
                .build();
            evaluation.addDetail(detail);
        }
    }

    private CompetencyComparison mapToComparison(EvaluationDetail detail) {
        String indicator = "ALIGNED";
        if (detail.getGap() != null) {
            if (detail.getGap() > SIGNIFICANT_GAP_THRESHOLD) {
                indicator = "SIGNIFICANT_GAP";
            } else if (detail.getGap() > 0) {
                indicator = "MINOR_GAP";
            }
        }

        return CompetencyComparison.builder()
            .competencyId(detail.getCompetencyId())
            .competencyName(detail.getCompetencyName())
            .category(detail.getCompetencyCategory())
            .expectedLevel(detail.getExpectedLevel())
            .selfLevel(detail.getSelfLevel())
            .managerLevel(detail.getManagerLevel())
            .gap(detail.getGap())
            .gapIndicator(indicator)
            .build();
    }

    private RadarChartData buildRadarChart(List<CompetencyComparison> comparisons) {
        return RadarChartData.builder()
            .labels(comparisons.stream().map(CompetencyComparison::getCompetencyName).collect(Collectors.toList()))
            .selfLevels(comparisons.stream().map(CompetencyComparison::getSelfLevel).collect(Collectors.toList()))
            .managerLevels(comparisons.stream().map(CompetencyComparison::getManagerLevel).collect(Collectors.toList()))
            .expectedLevels(comparisons.stream().map(CompetencyComparison::getExpectedLevel).collect(Collectors.toList()))
            .build();
    }

    private EvaluationSummary mapToSummary(IndividualEvaluation eval) {
        double avgLevel = eval.getDetails().stream()
            .filter(d -> d.getFinalLevel() != null)
            .mapToInt(EvaluationDetail::getFinalLevel)
            .average()
            .orElse(0);

        return EvaluationSummary.builder()
            .id(eval.getId())
            .evaluationCode(eval.getEvaluationCode())
            .validatedAt(eval.getValidatedAt())
            .ladderStepName(eval.getLadderStepName())
            .competenciesEvaluated((int) eval.getDetails().stream().filter(d -> d.getFinalLevel() != null).count())
            .averageLevel(avgLevel)
            .build();
    }

    private EvaluationResponse mapToResponse(IndividualEvaluation evaluation) {
        return EvaluationResponse.builder()
            .id(evaluation.getId())
            .evaluationCode(evaluation.getEvaluationCode())
            .employeeId(evaluation.getEmployeeId())
            .employeeName(evaluation.getEmployeeName())
            .managerId(evaluation.getManagerId())
            .managerName(evaluation.getManagerName())
            .ladderId(evaluation.getLadderId())
            .ladderName(evaluation.getLadderName())
            .ladderStepId(evaluation.getLadderStepId())
            .ladderStepName(evaluation.getLadderStepName())
            .departmentId(evaluation.getDepartmentId())
            .status(evaluation.getStatus())
            .initiatedAt(evaluation.getInitiatedAt())
            .selfEvalDeadline(evaluation.getSelfEvalDeadline())
            .selfEvalSubmittedAt(evaluation.getSelfEvalSubmittedAt())
            .mgrEvalDeadline(evaluation.getMgrEvalDeadline())
            .mgrEvalSubmittedAt(evaluation.getMgrEvalSubmittedAt())
            .validatedAt(evaluation.getValidatedAt())
            .hasSignificantGap(evaluation.isHasSignificantGap())
            .maxGap(evaluation.getMaxGap())
            .competenciesWithGapCount(evaluation.getCompetenciesWithGapCount())
            .selfEvalComment(evaluation.getSelfEvalComment())
            .mgrEvalComment(evaluation.getMgrEvalComment())
            .consolidationComment(evaluation.getConsolidationComment())
            .details(evaluation.getDetails().stream().map(this::mapDetailToResponse).collect(Collectors.toList()))
            .alerts(evaluation.getAlerts().stream().map(this::mapAlertToResponse).collect(Collectors.toList()))
            .selfEvalOverdue(evaluation.isSelfEvalOverdue())
            .mgrEvalOverdue(evaluation.isMgrEvalOverdue())
            .build();
    }

    private EvaluationDetailResponse mapDetailToResponse(EvaluationDetail detail) {
        return EvaluationDetailResponse.builder()
            .id(detail.getId())
            .competencyId(detail.getCompetencyId())
            .competencyName(detail.getCompetencyName())
            .competencyCategory(detail.getCompetencyCategory())
            .mandatory(detail.isMandatory())
            .expectedLevel(detail.getExpectedLevel())
            .currentOfficialLevel(detail.getCurrentOfficialLevel())
            .selfLevel(detail.getSelfLevel())
            .selfComment(detail.getSelfComment())
            .managerLevel(detail.getManagerLevel())
            .managerComment(detail.getManagerComment())
            .finalLevel(detail.getFinalLevel())
            .finalComment(detail.getFinalComment())
            .gap(detail.getGap())
            .gapVsExpected(detail.getGapVsExpected())
            .requiresDevelopment(detail.isRequiresDevelopment())
            .hasSignificantGap(detail.hasSignificantGap())
            .build();
    }

    private AlertResponse mapAlertToResponse(EvaluationAlert alert) {
        return AlertResponse.builder()
            .id(alert.getId())
            .competencyId(alert.getCompetencyId())
            .competencyName(alert.getCompetencyName())
            .selfLevel(alert.getSelfLevel())
            .managerLevel(alert.getManagerLevel())
            .gap(alert.getGap())
            .status(alert.getStatus())
            .hrbpId(alert.getHrbpId())
            .hrbpName(alert.getHrbpName())
            .alertedAt(alert.getAlertedAt())
            .acknowledgedAt(alert.getAcknowledgedAt())
            .resolvedAt(alert.getResolvedAt())
            .resolutionComment(alert.getResolutionComment())
            .build();
    }
}
