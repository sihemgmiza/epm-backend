package com.epm.promotion.service;

import com.epm.common.exception.EpmException;
import com.epm.promotion.dto.*;
import com.epm.promotion.entity.PromotionObjective;
import com.epm.promotion.entity.StepPromotion;
import com.epm.promotion.enums.PromotionStatus;
import com.epm.promotion.repository.StepPromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service principal pour la gestion des promotions step ladder
 * Epic 17 - Promotion Step Ladder
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final StepPromotionRepository promotionRepository;
    // TODO: Inject CareerLadderClient, EmployeeSkillClient, ObjectiveClient

    private static final int MAX_GAPS_ALLOWED = 5; // RG-PSL-04
    private static final int DEFAULT_OBJECTIVE_MONTHS = 6;

    /**
     * Proposer une promotion
     * US-PSL-001: Sélection du step target lors de l'évaluation
     * RG-PSL-01: Une promotion ne peut être proposée que pendant une évaluation formelle
     */
    @Transactional
    public PromotionResponse proposePromotion(ProposePromotionRequest request, UUID proposedBy, String proposedByName) {
        log.info("Proposing promotion for employee: {} to step: {}", request.getEmployeeId(), request.getTargetStepId());

        // Vérifier qu'il n'y a pas déjà une promotion active
        promotionRepository.findActivePromotionForEmployee(request.getEmployeeId())
            .ifPresent(p -> {
                throw EpmException.conflict("An active promotion already exists for this employee");
            });

        // TODO: Load employee details, current step, target step from Career Ladder service
        // TODO: Verify RG-PSL-02: target step > current step
        // TODO: Verify RG-PSL-03: employee has a career ladder

        // Calculate gaps (mock data for now)
        List<StepPromotion.GapDetail> gapDetails = calculateGaps(request.getEmployeeId(), request.getTargetStepId());
        int gapCount = (int) gapDetails.stream().filter(g -> g.getGap() >= 2).count();
        int totalCompetencies = gapDetails.size();
        int competenciesMet = (int) gapDetails.stream().filter(g -> g.getGap() <= 0).count();
        BigDecimal adequacyScore = BigDecimal.valueOf(competenciesMet * 100.0 / totalCompetencies)
            .setScale(2, RoundingMode.HALF_UP);

        StepPromotion promotion = StepPromotion.builder()
            .employeeId(request.getEmployeeId())
            .employeeName("Employee Name") // TODO: Get from employee service
            .ladderId(UUID.randomUUID()) // TODO: Get from ladder service
            .ladderName("Career Ladder") // TODO: Get from ladder service
            .sourceStepId(UUID.randomUUID()) // TODO: Get current step
            .sourceStepName("Current Step")
            .sourceStepOrder(1)
            .targetStepId(request.getTargetStepId())
            .targetStepName("Target Step")
            .targetStepOrder(2)
            .evaluationId(request.getEvaluationId())
            .proposedBy(proposedBy)
            .proposedByName(proposedByName)
            .gapCount(gapCount)
            .adequacyScore(adequacyScore)
            .totalCompetencies(totalCompetencies)
            .competenciesMet(competenciesMet)
            .gapDetails(gapDetails)
            .build();

        // RG-PSL-04/05: Vérifier si la promotion est autorisée
        if (gapCount > MAX_GAPS_ALLOWED) {
            promotion.setStatus(PromotionStatus.BLOCKED);
            promotion.setBlockReason(String.format(
                "Promotion bloquée: %d compétences avec gap ≥ 2 (maximum autorisé: %d). " +
                "Le gap est trop important pour être réalisable via des objectifs SMART.",
                gapCount, MAX_GAPS_ALLOWED));
            log.warn("Promotion blocked for employee {}: {} gaps > {}", 
                    request.getEmployeeId(), gapCount, MAX_GAPS_ALLOWED);
        } else {
            promotion.setStatus(PromotionStatus.PROPOSED);
        }

        promotion = promotionRepository.save(promotion);

        log.info("Promotion proposed with code: {}, status: {}", 
                promotion.getPromotionCode(), promotion.getStatus());
        return mapToResponse(promotion);
    }

    /**
     * Récupérer la vue comparative
     * US-PSL-002: Affichage comparatif Step Actuel vs Target
     * US-PSL-004: Calcul et affichage des gaps vs step target
     */
    @Transactional(readOnly = true)
    public ComparativeViewResponse getComparativeView(UUID employeeId, UUID targetStepId) {
        log.info("Getting comparative view for employee: {} to step: {}", employeeId, targetStepId);

        // TODO: Load from Career Ladder service
        List<StepPromotion.GapDetail> gapDetails = calculateGaps(employeeId, targetStepId);
        
        List<CompetencyComparison> comparisons = gapDetails.stream()
            .map(this::mapGapToComparison)
            .collect(Collectors.toList());

        int gapCount = (int) comparisons.stream().filter(c -> c.getGap() >= 2).count();
        int totalCompetencies = comparisons.size();
        int competenciesMet = (int) comparisons.stream().filter(CompetencyComparison::isMet).count();
        BigDecimal adequacyScore = BigDecimal.valueOf(competenciesMet * 100.0 / totalCompetencies)
            .setScale(2, RoundingMode.HALF_UP);

        boolean promotionAllowed = gapCount <= MAX_GAPS_ALLOWED;
        String blockReason = promotionAllowed ? null :
            String.format("Trop de gaps significatifs: %d (max: %d)", gapCount, MAX_GAPS_ALLOWED);

        List<SuggestedObjective> suggestedObjectives = generateSuggestedObjectives(gapDetails);

        return ComparativeViewResponse.builder()
            .employeeId(employeeId)
            .employeeName("Employee Name")
            .currentStep(StepInfo.builder().id(UUID.randomUUID()).name("Current Step").order(1).build())
            .targetStep(StepInfo.builder().id(targetStepId).name("Target Step").order(2).build())
            .stepGap(1)
            .comparisons(comparisons)
            .totalCompetencies(totalCompetencies)
            .gapCount(gapCount)
            .adequacyScore(adequacyScore)
            .promotionAllowed(promotionAllowed)
            .blockReason(blockReason)
            .suggestedObjectives(suggestedObjectives)
            .build();
    }

    /**
     * Valider une promotion et générer les objectifs
     * US-PSL-005: Validation règle des 5 compétences à gap ≥ 2
     * US-PSL-006: Génération auto des objectifs de promotion
     */
    @Transactional
    public PromotionResponse validatePromotion(UUID promotionId, ValidatePromotionRequest request, UUID validatedBy) {
        log.info("Validating promotion: {}", promotionId);

        StepPromotion promotion = getPromotionOrThrow(promotionId);

        if (promotion.getStatus() != PromotionStatus.PROPOSED) {
            throw EpmException.badRequest("Promotion cannot be validated in status: " + promotion.getStatus());
        }

        if (!promotion.isPromotionAllowed()) {
            throw EpmException.businessRule("RG-PSL-05", "Promotion cannot be validated: too many gaps");
        }

        // Generate SMART objectives for competencies with gaps
        generatePromotionObjectives(promotion);

        promotion.setStatus(PromotionStatus.VALIDATED);
        promotion.setValidatedBy(validatedBy);
        promotion.setValidatedAt(LocalDateTime.now());
        promotion.setValidationComment(request.getComment());
        promotion.setTargetCompletionDate(request.getTargetCompletionDate() != null ?
            request.getTargetCompletionDate() :
            LocalDateTime.now().plusMonths(DEFAULT_OBJECTIVE_MONTHS));

        // RG-PSL-07: Vérifier qu'il y a au moins un objectif
        if (promotion.getObjectives().isEmpty()) {
            throw EpmException.businessRule("RG-PSL-07", 
                "Promotion must have at least one SMART objective");
        }

        promotion = promotionRepository.save(promotion);

        log.info("Promotion validated: {}", promotion.getPromotionCode());
        return mapToResponse(promotion);
    }

    /**
     * Démarrer la progression (passer en IN_PROGRESS)
     */
    @Transactional
    public PromotionResponse startProgress(UUID promotionId) {
        StepPromotion promotion = getPromotionOrThrow(promotionId);

        if (promotion.getStatus() != PromotionStatus.VALIDATED) {
            throw EpmException.badRequest("Promotion must be validated before starting progress");
        }

        promotion.setStatus(PromotionStatus.IN_PROGRESS);
        
        // Start all objectives
        promotion.getObjectives().forEach(obj -> {
            if (obj.getStatus() == PromotionObjective.ObjectiveStatus.PENDING) {
                obj.setStatus(PromotionObjective.ObjectiveStatus.IN_PROGRESS);
            }
        });

        promotion = promotionRepository.save(promotion);
        return mapToResponse(promotion);
    }

    /**
     * Marquer un objectif comme atteint
     */
    @Transactional
    public PromotionResponse completeObjective(UUID promotionId, UUID objectiveId, 
                                               CompleteObjectiveRequest request, UUID managerId) {
        StepPromotion promotion = getPromotionOrThrow(promotionId);

        PromotionObjective objective = promotion.getObjectives().stream()
            .filter(o -> o.getId().equals(objectiveId))
            .findFirst()
            .orElseThrow(() -> EpmException.notFound("Objective", objectiveId));

        objective.markAchieved(request.getAchievedLevel(), request.getComment());

        // Check if all objectives are achieved
        if (promotion.areAllObjectivesAchieved()) {
            // RG-PSL-08: Le changement de step effectif n'intervient qu'à l'atteinte des objectifs
            promotion.setStatus(PromotionStatus.COMPLETED);
            promotion.setCompletedAt(LocalDateTime.now());
            
            // TODO: Update employee's current step in Career Ladder service
            log.info("All objectives achieved, promotion completed: {}", promotion.getPromotionCode());
        }

        promotion = promotionRepository.save(promotion);
        return mapToResponse(promotion);
    }

    /**
     * Simuler une promotion (mode what-if)
     * US-PSL-009: Simulation de promotion
     */
    @Transactional(readOnly = true)
    public SimulationResponse simulatePromotion(SimulatePromotionRequest request) {
        log.info("Simulating promotion for employee: {}", request.getEmployeeId());

        // Calculate real gaps
        List<StepPromotion.GapDetail> realGaps = calculateGaps(request.getEmployeeId(), request.getTargetStepId());
        
        // Apply virtual levels if provided
        List<StepPromotion.GapDetail> simulatedGaps = new ArrayList<>(realGaps);
        if (request.getVirtualLevels() != null) {
            Map<UUID, Integer> virtualMap = request.getVirtualLevels().stream()
                .collect(Collectors.toMap(VirtualSkillLevel::getCompetencyId, VirtualSkillLevel::getLevel));
            
            simulatedGaps = realGaps.stream()
                .map(g -> {
                    Integer virtualLevel = virtualMap.get(g.getCompetencyId());
                    if (virtualLevel != null) {
                        return StepPromotion.GapDetail.builder()
                            .competencyId(g.getCompetencyId())
                            .competencyName(g.getCompetencyName())
                            .category(g.getCategory())
                            .currentLevel(virtualLevel)
                            .requiredLevel(g.getRequiredLevel())
                            .gap(g.getRequiredLevel() - virtualLevel)
                            .critical(g.isCritical())
                            .build();
                    }
                    return g;
                })
                .collect(Collectors.toList());
        }

        int realGapCount = (int) realGaps.stream().filter(g -> g.getGap() >= 2).count();
        int simulatedGapCount = (int) simulatedGaps.stream().filter(g -> g.getGap() >= 2).count();

        return SimulationResponse.builder()
            .employeeId(request.getEmployeeId())
            .employeeName("Employee Name")
            .currentStep(StepInfo.builder().id(UUID.randomUUID()).name("Current").order(1).build())
            .targetStep(StepInfo.builder().id(request.getTargetStepId()).name("Target").order(2).build())
            .realComparisons(realGaps.stream().map(this::mapGapToComparison).collect(Collectors.toList()))
            .simulatedComparisons(simulatedGaps.stream().map(this::mapGapToComparison).collect(Collectors.toList()))
            .realGapCount(realGapCount)
            .simulatedGapCount(simulatedGapCount)
            .realPromotionAllowed(realGapCount <= MAX_GAPS_ALLOWED)
            .simulatedPromotionAllowed(simulatedGapCount <= MAX_GAPS_ALLOWED)
            .suggestedObjectives(generateSuggestedObjectives(simulatedGaps))
            .simulationNote("MODE SIMULATION - Ces données ne sont pas enregistrées")
            .build();
    }

    /**
     * Récupérer le dashboard des promotions
     * US-PSL-008: Dashboard des promotions en cours
     */
    @Transactional(readOnly = true)
    public PromotionDashboardResponse getDashboard() {
        return PromotionDashboardResponse.builder()
            .totalProposed(promotionRepository.countByStatus(PromotionStatus.PROPOSED))
            .totalValidated(promotionRepository.countByStatus(PromotionStatus.VALIDATED))
            .totalInProgress(promotionRepository.countByStatus(PromotionStatus.IN_PROGRESS))
            .totalCompleted(promotionRepository.countByStatus(PromotionStatus.COMPLETED))
            .totalBlocked(promotionRepository.countByStatus(PromotionStatus.BLOCKED))
            .averageCompletionDays(promotionRepository.getAverageCompletionDays() != null ? 
                promotionRepository.getAverageCompletionDays() : 0.0)
            .build();
    }

    /**
     * Récupérer l'historique des promotions d'un employé
     * US-PSL-007: Historique des promotions de step
     */
    @Transactional(readOnly = true)
    public PromotionHistoryResponse getEmployeeHistory(UUID employeeId) {
        List<StepPromotion> promotions = promotionRepository.findByEmployeeIdOrderByProposedAtDesc(employeeId);
        
        List<PromotionSummary> summaries = promotions.stream()
            .map(this::mapToSummary)
            .collect(Collectors.toList());

        return PromotionHistoryResponse.builder()
            .employeeId(employeeId)
            .employeeName(promotions.isEmpty() ? null : promotions.get(0).getEmployeeName())
            .promotions(summaries)
            .totalPromotions(summaries.size())
            .completedPromotions((int) summaries.stream()
                .filter(s -> s.getStatus() == PromotionStatus.COMPLETED).count())
            .build();
    }

    /**
     * Récupérer une promotion par ID
     */
    @Transactional(readOnly = true)
    public PromotionResponse getPromotion(UUID promotionId) {
        return mapToResponse(getPromotionOrThrow(promotionId));
    }

    /**
     * Récupérer les gaps d'une promotion
     */
    @Transactional(readOnly = true)
    public List<GapDetailResponse> getPromotionGaps(UUID promotionId) {
        StepPromotion promotion = getPromotionOrThrow(promotionId);
        return promotion.getGapDetails().stream()
            .map(g -> GapDetailResponse.builder()
                .competencyId(g.getCompetencyId())
                .competencyName(g.getCompetencyName())
                .category(g.getCategory())
                .currentLevel(g.getCurrentLevel())
                .requiredLevel(g.getRequiredLevel())
                .gap(g.getGap())
                .critical(g.isCritical())
                .build())
            .collect(Collectors.toList());
    }

    /**
     * Mettre à jour un objectif de promotion
     */
    @Transactional
    public PromotionResponse updateObjective(UUID promotionId, UUID objectiveId, UpdateObjectiveRequest request) {
        StepPromotion promotion = getPromotionOrThrow(promotionId);

        PromotionObjective objective = promotion.getObjectives().stream()
            .filter(o -> o.getId().equals(objectiveId))
            .findFirst()
            .orElseThrow(() -> EpmException.notFound("Objective", objectiveId));

        if (request.getTargetLevel() != null) objective.setTargetLevel(request.getTargetLevel());
        if (request.getTargetDate() != null) objective.setTargetDate(request.getTargetDate());
        if (request.getObjectiveTitle() != null) objective.setObjectiveTitle(request.getObjectiveTitle());
        if (request.getObjectiveDescription() != null) objective.setObjectiveDescription(request.getObjectiveDescription());
        if (request.getProgressPercentage() != null) objective.setProgressPercentage(request.getProgressPercentage());

        promotion = promotionRepository.save(promotion);
        return mapToResponse(promotion);
    }

    /**
     * Récupérer les promotions actives
     */
    @Transactional(readOnly = true)
    public Page<PromotionResponse> getActivePromotions(Pageable pageable) {
        return promotionRepository.findActivePromotions(pageable).map(this::mapToResponse);
    }

    // ==================== HELPER METHODS ====================

    private StepPromotion getPromotionOrThrow(UUID promotionId) {
        return promotionRepository.findById(promotionId)
            .orElseThrow(() -> EpmException.notFound("Promotion", promotionId));
    }

    private List<StepPromotion.GapDetail> calculateGaps(UUID employeeId, UUID targetStepId) {
        // TODO: Replace with actual Career Ladder and Employee Skill service calls
        return List.of(
            StepPromotion.GapDetail.builder()
                .competencyId(UUID.randomUUID()).competencyName("Java").category("HARD")
                .currentLevel(3).requiredLevel(4).gap(1).critical(true).build(),
            StepPromotion.GapDetail.builder()
                .competencyId(UUID.randomUUID()).competencyName("Spring Boot").category("HARD")
                .currentLevel(2).requiredLevel(4).gap(2).critical(true).build(),
            StepPromotion.GapDetail.builder()
                .competencyId(UUID.randomUUID()).competencyName("Leadership").category("SOFT")
                .currentLevel(2).requiredLevel(3).gap(1).critical(false).build(),
            StepPromotion.GapDetail.builder()
                .competencyId(UUID.randomUUID()).competencyName("Architecture").category("HARD")
                .currentLevel(1).requiredLevel(3).gap(2).critical(true).build()
        );
    }

    private void generatePromotionObjectives(StepPromotion promotion) {
        for (StepPromotion.GapDetail gap : promotion.getGapDetails()) {
            if (gap.getGap() > 0) {
                PromotionObjective objective = PromotionObjective.builder()
                    .competencyId(gap.getCompetencyId())
                    .competencyName(gap.getCompetencyName())
                    .currentLevel(gap.getCurrentLevel())
                    .targetLevel(gap.getRequiredLevel())
                    .gap(gap.getGap())
                    .objectiveTitle(String.format("Atteindre niveau %d en %s", 
                        gap.getRequiredLevel(), gap.getCompetencyName()))
                    .objectiveDescription(String.format(
                        "Développer la compétence %s du niveau %d (actuel) au niveau %d (requis pour %s)",
                        gap.getCompetencyName(), gap.getCurrentLevel(), 
                        gap.getRequiredLevel(), promotion.getTargetStepName()))
                    .targetDate(LocalDate.now().plusMonths(DEFAULT_OBJECTIVE_MONTHS))
                    .status(PromotionObjective.ObjectiveStatus.PENDING)
                    .autoGenerated(true)
                    .build();
                promotion.addObjective(objective);
            }
        }
    }

    private List<SuggestedObjective> generateSuggestedObjectives(List<StepPromotion.GapDetail> gaps) {
        return gaps.stream()
            .filter(g -> g.getGap() > 0)
            .map(g -> SuggestedObjective.builder()
                .competencyId(g.getCompetencyId())
                .competencyName(g.getCompetencyName())
                .currentLevel(g.getCurrentLevel())
                .targetLevel(g.getRequiredLevel())
                .gap(g.getGap())
                .suggestedTitle(String.format("Atteindre niveau %d en %s", 
                    g.getRequiredLevel(), g.getCompetencyName()))
                .suggestedTargetDate(LocalDate.now().plusMonths(DEFAULT_OBJECTIVE_MONTHS))
                .build())
            .collect(Collectors.toList());
    }

    private CompetencyComparison mapGapToComparison(StepPromotion.GapDetail gap) {
        String indicator = "NO_GAP";
        if (gap.getGap() >= 3) indicator = "CRITICAL";
        else if (gap.getGap() >= 2) indicator = "SIGNIFICANT";
        else if (gap.getGap() > 0) indicator = "MINOR";

        return CompetencyComparison.builder()
            .competencyId(gap.getCompetencyId())
            .competencyName(gap.getCompetencyName())
            .category(gap.getCategory())
            .currentLevel(gap.getCurrentLevel())
            .requiredLevel(gap.getRequiredLevel())
            .gap(gap.getGap())
            .isMet(gap.getGap() <= 0)
            .gapIndicator(indicator)
            .build();
    }

    private PromotionResponse mapToResponse(StepPromotion promotion) {
        return PromotionResponse.builder()
            .id(promotion.getId())
            .promotionCode(promotion.getPromotionCode())
            .employeeId(promotion.getEmployeeId())
            .employeeName(promotion.getEmployeeName())
            .ladderId(promotion.getLadderId())
            .ladderName(promotion.getLadderName())
            .sourceStepId(promotion.getSourceStepId())
            .sourceStepName(promotion.getSourceStepName())
            .sourceStepOrder(promotion.getSourceStepOrder())
            .targetStepId(promotion.getTargetStepId())
            .targetStepName(promotion.getTargetStepName())
            .targetStepOrder(promotion.getTargetStepOrder())
            .stepGap(promotion.getStepGap())
            .evaluationId(promotion.getEvaluationId())
            .proposedBy(promotion.getProposedBy())
            .proposedByName(promotion.getProposedByName())
            .proposedAt(promotion.getProposedAt())
            .status(promotion.getStatus())
            .gapCount(promotion.getGapCount())
            .adequacyScore(promotion.getAdequacyScore())
            .totalCompetencies(promotion.getTotalCompetencies())
            .competenciesMet(promotion.getCompetenciesMet())
            .promotionAllowed(promotion.isPromotionAllowed())
            .blockReason(promotion.getBlockReason())
            .validationComment(promotion.getValidationComment())
            .validatedAt(promotion.getValidatedAt())
            .targetCompletionDate(promotion.getTargetCompletionDate())
            .completedAt(promotion.getCompletedAt())
            .objectivesProgress(promotion.getObjectivesProgress())
            .gapDetails(promotion.getGapDetails().stream()
                .map(g -> GapDetailResponse.builder()
                    .competencyId(g.getCompetencyId())
                    .competencyName(g.getCompetencyName())
                    .category(g.getCategory())
                    .currentLevel(g.getCurrentLevel())
                    .requiredLevel(g.getRequiredLevel())
                    .gap(g.getGap())
                    .critical(g.isCritical())
                    .build())
                .collect(Collectors.toList()))
            .objectives(promotion.getObjectives().stream()
                .map(this::mapObjectiveToResponse)
                .collect(Collectors.toList()))
            .build();
    }

    private ObjectiveResponse mapObjectiveToResponse(PromotionObjective objective) {
        return ObjectiveResponse.builder()
            .id(objective.getId())
            .competencyId(objective.getCompetencyId())
            .competencyName(objective.getCompetencyName())
            .currentLevel(objective.getCurrentLevel())
            .targetLevel(objective.getTargetLevel())
            .gap(objective.getGap())
            .objectiveTitle(objective.getObjectiveTitle())
            .objectiveDescription(objective.getObjectiveDescription())
            .targetDate(objective.getTargetDate())
            .status(objective.getStatus())
            .progressPercentage(objective.getProgressPercentage())
            .achievedAt(objective.getAchievedAt())
            .achievedLevel(objective.getAchievedLevel())
            .managerComment(objective.getManagerComment())
            .employeeComment(objective.getEmployeeComment())
            .overdue(objective.isOverdue())
            .autoGenerated(objective.isAutoGenerated())
            .build();
    }

    private PromotionSummary mapToSummary(StepPromotion promotion) {
        return PromotionSummary.builder()
            .id(promotion.getId())
            .promotionCode(promotion.getPromotionCode())
            .employeeName(promotion.getEmployeeName())
            .ladderName(promotion.getLadderName())
            .sourceStepName(promotion.getSourceStepName())
            .targetStepName(promotion.getTargetStepName())
            .status(promotion.getStatus())
            .proposedAt(promotion.getProposedAt())
            .objectivesProgress(promotion.getObjectivesProgress())
            .build();
    }
}
