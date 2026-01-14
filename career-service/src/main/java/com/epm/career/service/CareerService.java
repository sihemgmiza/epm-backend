package com.epm.career.service;

import com.epm.career.dto.*;
import com.epm.career.entity.*;
import com.epm.career.repository.*;
import com.epm.common.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CareerService {

    private final CareerFiliereRepository filiereRepository;
    private final CareerLadderRepository ladderRepository;
    private final CareerLadderStepRepository stepRepository;
    private final LadderStepCompetencyRepository stepCompetencyRepository;
    private final EmployeeCareerPositionRepository positionRepository;
    private final CareerProgressionHistoryRepository historyRepository;
    private final BadgeAutoRuleRepository badgeRuleRepository;

    // ============ FILIÈRE OPERATIONS ============
    
    @Cacheable(value = "filieres", key = "'all'")
    @Transactional(readOnly = true)
    public List<FiliereDTO> getAllFilieres() {
        return filiereRepository.findByIsActiveTrueOrderByDisplayOrderAsc()
            .stream()
            .map(this::toFiliereDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FiliereDTO getFiliereById(UUID id) {
        CareerFiliere filiere = filiereRepository.findByIdWithLadders(id)
            .orElseThrow(() -> new ResourceNotFoundException("Filière", "id", id));
        return toFiliereDTOWithLadders(filiere);
    }

    @CacheEvict(value = "filieres", allEntries = true)
    public FiliereDTO createFiliere(FiliereCreateDTO dto) {
        if (filiereRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Filière", "code", dto.getCode());
        }
        
        CareerFiliere filiere = CareerFiliere.builder()
            .code(dto.getCode())
            .name(dto.getName())
            .description(dto.getDescription())
            .displayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0)
            .iconName(dto.getIconName())
            .colorCode(dto.getColorCode())
            .isActive(true)
            .build();
        
        return toFiliereDTO(filiereRepository.save(filiere));
    }

    @CacheEvict(value = "filieres", allEntries = true)
    public FiliereDTO updateFiliere(UUID id, FiliereUpdateDTO dto) {
        CareerFiliere filiere = filiereRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Filière", "id", id));
        
        if (dto.getName() != null) filiere.setName(dto.getName());
        if (dto.getDescription() != null) filiere.setDescription(dto.getDescription());
        if (dto.getIsActive() != null) filiere.setIsActive(dto.getIsActive());
        if (dto.getDisplayOrder() != null) filiere.setDisplayOrder(dto.getDisplayOrder());
        if (dto.getIconName() != null) filiere.setIconName(dto.getIconName());
        if (dto.getColorCode() != null) filiere.setColorCode(dto.getColorCode());
        
        return toFiliereDTO(filiereRepository.save(filiere));
    }

    // ============ LADDER OPERATIONS ============
    
    @Transactional(readOnly = true)
    public LadderDTO getLadderById(UUID id) {
        CareerLadder ladder = ladderRepository.findByIdWithStepsAndCompetencies(id)
            .orElseThrow(() -> new ResourceNotFoundException("Ladder", "id", id));
        return toLadderDTOFull(ladder);
    }

    @Transactional(readOnly = true)
    public List<LadderDTO> getLaddersByFiliere(UUID filiereId) {
        return ladderRepository.findByFiliereIdAndIsActiveTrue(filiereId)
            .stream()
            .map(this::toLadderDTO)
            .collect(Collectors.toList());
    }

    public LadderDTO createLadder(LadderCreateDTO dto) {
        if (ladderRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Ladder", "code", dto.getCode());
        }
        
        CareerFiliere filiere = filiereRepository.findById(dto.getFiliereId())
            .orElseThrow(() -> new ResourceNotFoundException("Filière", "id", dto.getFiliereId()));
        
        CareerLadder ladder = CareerLadder.builder()
            .filiere(filiere)
            .code(dto.getCode())
            .name(dto.getName())
            .description(dto.getDescription())
            .minExperienceYears(dto.getMinExperienceYears())
            .maxExperienceYears(dto.getMaxExperienceYears())
            .displayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0)
            .isActive(true)
            .build();
        
        return toLadderDTO(ladderRepository.save(ladder));
    }

    // ============ STEP OPERATIONS ============
    
    @Transactional(readOnly = true)
    public LadderStepDTO getStepById(UUID id) {
        CareerLadderStep step = stepRepository.findByIdWithCompetencies(id)
            .orElseThrow(() -> new ResourceNotFoundException("Step", "id", id));
        return toStepDTOFull(step);
    }

    public LadderStepDTO createStep(LadderStepCreateDTO dto) {
        CareerLadder ladder = ladderRepository.findById(dto.getLadderId())
            .orElseThrow(() -> new ResourceNotFoundException("Ladder", "id", dto.getLadderId()));
        
        CareerLadderStep step = CareerLadderStep.builder()
            .ladder(ladder)
            .name(dto.getName())
            .description(dto.getDescription())
            .stepOrder(dto.getStepOrder())
            .minDurationMonths(dto.getMinDurationMonths())
            .salaryRangeMin(dto.getSalaryRangeMin())
            .salaryRangeMax(dto.getSalaryRangeMax())
            .isEntryPoint(dto.getIsEntryPoint() != null ? dto.getIsEntryPoint() : false)
            .isTerminal(dto.getIsTerminal() != null ? dto.getIsTerminal() : false)
            .build();
        
        step = stepRepository.save(step);
        
        // Add competencies if provided
        if (dto.getRequiredCompetencies() != null) {
            for (StepCompetencyCreateDTO compDto : dto.getRequiredCompetencies()) {
                addCompetencyToStep(step.getId(), compDto);
            }
        }
        
        return getStepById(step.getId());
    }

    public void addCompetencyToStep(UUID stepId, StepCompetencyCreateDTO dto) {
        CareerLadderStep step = stepRepository.findById(stepId)
            .orElseThrow(() -> new ResourceNotFoundException("Step", "id", stepId));
        
        LadderStepCompetency lsc = LadderStepCompetency.builder()
            .step(step)
            .requiredLevel(dto.getRequiredLevel())
            .isMandatory(dto.getIsMandatory() != null ? dto.getIsMandatory() : true)
            .weight(dto.getWeight() != null ? dto.getWeight() : BigDecimal.ONE)
            .build();
        
        stepCompetencyRepository.save(lsc);
    }

    // ============ EMPLOYEE POSITION OPERATIONS ============
    
    @Transactional(readOnly = true)
    public EmployeeCareerPositionDTO getEmployeePosition(UUID employeeId) {
        EmployeeCareerPosition position = positionRepository.findByEmployeeId(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("CareerPosition", "employeeId", employeeId));
        return toPositionDTO(position);
    }

    public EmployeeCareerPositionDTO assignPosition(CareerPositionCreateDTO dto) {
        // Check if employee already has a position
        Optional<EmployeeCareerPosition> existing = positionRepository.findByEmployeeId(dto.getEmployeeId());
        if (existing.isPresent()) {
            throw new BusinessRuleException("Employee already has a career position. Use progression instead.");
        }
        
        CareerLadder ladder = ladderRepository.findById(dto.getLadderId())
            .orElseThrow(() -> new ResourceNotFoundException("Ladder", "id", dto.getLadderId()));
        
        CareerLadderStep step = stepRepository.findById(dto.getStepId())
            .orElseThrow(() -> new ResourceNotFoundException("Step", "id", dto.getStepId()));
        
        EmployeeCareerPosition position = EmployeeCareerPosition.builder()
            .ladder(ladder)
            .currentStep(step)
            .startDate(dto.getStartDate())
            .promotionEligible(false)
            .gapsCount(0)
            .build();
        
        position = positionRepository.save(position);
        
        // Record in history
        CareerProgressionHistory history = CareerProgressionHistory.builder()
            .toStep(step)
            .progressionDate(dto.getStartDate())
            .progressionType(CareerProgressionHistory.ProgressionType.ENTRY)
            .justification("Initial position assignment")
            .build();
        historyRepository.save(history);
        
        return toPositionDTO(position);
    }

    // ============ TRIPLE SCORE CALCULATION ============
    
    /**
     * Calculate Triple Score for an employee at a specific step
     * Triple Score = (Adequacy * 0.4) + (Potential * 0.3) + (Performance * 0.3)
     */
    public TripleScoreDTO calculateTripleScore(UUID employeeId, UUID stepId) {
        CareerLadderStep step = stepRepository.findByIdWithCompetencies(stepId)
            .orElseThrow(() -> new ResourceNotFoundException("Step", "id", stepId));
        
        List<LadderStepCompetency> requirements = step.getRequiredCompetencies();
        List<CompetencyGapDTO> gaps = new ArrayList<>();
        
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal weightedSum = BigDecimal.ZERO;
        int gapCount = 0;
        
        for (LadderStepCompetency req : requirements) {
            // In real implementation, fetch employee's current level from employee_skill table
            Integer currentLevel = 3; // Placeholder - would come from profile-service
            Integer requiredLevel = req.getRequiredLevel();
            int gap = requiredLevel - currentLevel;
            
            if (gap > 0) {
                gapCount++;
                gaps.add(CompetencyGapDTO.builder()
                    .competencyId(req.getCompetency().getId())
                    .competencyName(req.getCompetency().getName())
                    .requiredLevel(requiredLevel)
                    .currentLevel(currentLevel)
                    .gap(gap)
                    .isMandatory(req.getIsMandatory())
                    .build());
            }
            
            // Calculate weighted adequacy
            BigDecimal weight = req.getWeight();
            BigDecimal levelRatio = BigDecimal.valueOf(Math.min(currentLevel, requiredLevel))
                .divide(BigDecimal.valueOf(requiredLevel), 4, RoundingMode.HALF_UP);
            
            weightedSum = weightedSum.add(levelRatio.multiply(weight));
            totalWeight = totalWeight.add(weight);
        }
        
        // Adequacy Score (0-100)
        BigDecimal adequacyScore = totalWeight.compareTo(BigDecimal.ZERO) > 0
            ? weightedSum.divide(totalWeight, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
            : BigDecimal.ZERO;
        
        // Potential Score (placeholder - would be calculated from assessments)
        BigDecimal potentialScore = BigDecimal.valueOf(75);
        
        // Performance Score (placeholder - would come from evaluations)
        BigDecimal performanceScore = BigDecimal.valueOf(80);
        
        // Triple Score = (Adequacy * 0.4) + (Potential * 0.3) + (Performance * 0.3)
        BigDecimal tripleScore = adequacyScore.multiply(BigDecimal.valueOf(0.4))
            .add(potentialScore.multiply(BigDecimal.valueOf(0.3)))
            .add(performanceScore.multiply(BigDecimal.valueOf(0.3)))
            .setScale(2, RoundingMode.HALF_UP);
        
        // Promotion eligibility: max 5 competencies with gaps >= 2 levels
        long criticalGaps = gaps.stream()
            .filter(g -> g.getGap() >= 2 && g.getIsMandatory())
            .count();
        boolean promotionEligible = criticalGaps <= 5 && adequacyScore.compareTo(BigDecimal.valueOf(70)) >= 0;
        
        return TripleScoreDTO.builder()
            .employeeId(employeeId)
            .stepId(stepId)
            .adequacyScore(adequacyScore.setScale(2, RoundingMode.HALF_UP))
            .potentialScore(potentialScore)
            .performanceScore(performanceScore)
            .tripleScore(tripleScore)
            .promotionEligible(promotionEligible)
            .gapsCount(gapCount)
            .gaps(gaps)
            .build();
    }

    // ============ PROGRESSION OPERATIONS ============
    
    public ProgressionHistoryDTO recordProgression(ProgressionCreateDTO dto) {
        EmployeeCareerPosition position = positionRepository.findByEmployeeId(dto.getEmployeeId())
            .orElseThrow(() -> new ResourceNotFoundException("CareerPosition", "employeeId", dto.getEmployeeId()));
        
        CareerLadderStep toStep = stepRepository.findById(dto.getToStepId())
            .orElseThrow(() -> new ResourceNotFoundException("Step", "id", dto.getToStepId()));
        
        CareerLadderStep fromStep = position.getCurrentStep();
        
        // Create history record
        CareerProgressionHistory history = CareerProgressionHistory.builder()
            .fromStep(fromStep)
            .toStep(toStep)
            .progressionDate(dto.getProgressionDate())
            .progressionType(CareerProgressionHistory.ProgressionType.valueOf(dto.getProgressionType()))
            .justification(dto.getJustification())
            .build();
        
        // Capture scores snapshot
        TripleScoreDTO scores = calculateTripleScore(dto.getEmployeeId(), dto.getToStepId());
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("adequacyScore", scores.getAdequacyScore());
        snapshot.put("tripleScore", scores.getTripleScore());
        snapshot.put("gapsCount", scores.getGapsCount());
        history.setScoresSnapshot(snapshot);
        
        history = historyRepository.save(history);
        
        // Update current position
        position.setCurrentStep(toStep);
        position.setStartDate(dto.getProgressionDate());
        position.setAdequacyScore(scores.getAdequacyScore());
        position.setTripleScore(scores.getTripleScore());
        position.setGapsCount(scores.getGapsCount());
        position.setPromotionEligible(scores.getPromotionEligible());
        positionRepository.save(position);
        
        return toHistoryDTO(history);
    }

    @Transactional(readOnly = true)
    public List<ProgressionHistoryDTO> getEmployeeHistory(UUID employeeId) {
        return historyRepository.findByEmployeeIdOrderByProgressionDateDesc(employeeId)
            .stream()
            .map(this::toHistoryDTO)
            .collect(Collectors.toList());
    }

    // ============ DASHBOARD ============
    
    @Transactional(readOnly = true)
    public CareerDashboardDTO getDashboard() {
        List<CareerFiliere> filieres = filiereRepository.findByIsActiveTrueOrderByDisplayOrderAsc();
        
        Map<String, Integer> byFiliere = positionRepository.countByFiliere()
            .stream()
            .collect(Collectors.toMap(
                arr -> (String) arr[0],
                arr -> ((Long) arr[1]).intValue()
            ));
        
        Map<String, Integer> byStep = positionRepository.countByStep()
            .stream()
            .collect(Collectors.toMap(
                arr -> (String) arr[0],
                arr -> ((Long) arr[1]).intValue()
            ));
        
        List<ProgressionHistoryDTO> recentProgressions = historyRepository
            .findRecentProgressions(PageRequest.of(0, 10))
            .getContent()
            .stream()
            .map(this::toHistoryDTO)
            .collect(Collectors.toList());
        
        return CareerDashboardDTO.builder()
            .totalEmployeesWithPosition((int) positionRepository.count())
            .totalLadders((int) ladderRepository.count())
            .totalSteps((int) stepRepository.count())
            .promotionEligibleCount(positionRepository.countPromotionEligible().intValue())
            .averageAdequacyScore(positionRepository.findAverageAdequacyScore())
            .employeesByFiliere(byFiliere)
            .employeesByStep(byStep)
            .recentProgressions(recentProgressions)
            .build();
    }

    // ============ MAPPING METHODS ============
    
    private FiliereDTO toFiliereDTO(CareerFiliere entity) {
        return FiliereDTO.builder()
            .id(entity.getId())
            .code(entity.getCode())
            .name(entity.getName())
            .description(entity.getDescription())
            .isActive(entity.getIsActive())
            .displayOrder(entity.getDisplayOrder())
            .iconName(entity.getIconName())
            .colorCode(entity.getColorCode())
            .ladderCount(entity.getLadders() != null ? entity.getLadders().size() : 0)
            .build();
    }

    private FiliereDTO toFiliereDTOWithLadders(CareerFiliere entity) {
        FiliereDTO dto = toFiliereDTO(entity);
        dto.setLadders(entity.getLadders().stream()
            .map(l -> LadderSummaryDTO.builder()
                .id(l.getId())
                .code(l.getCode())
                .name(l.getName())
                .stepCount(l.getSteps().size())
                .employeeCount(ladderRepository.countEmployeesByLadderId(l.getId()).intValue())
                .build())
            .collect(Collectors.toList()));
        return dto;
    }

    private LadderDTO toLadderDTO(CareerLadder entity) {
        return LadderDTO.builder()
            .id(entity.getId())
            .filiereId(entity.getFiliere().getId())
            .filiereName(entity.getFiliere().getName())
            .code(entity.getCode())
            .name(entity.getName())
            .description(entity.getDescription())
            .minExperienceYears(entity.getMinExperienceYears())
            .maxExperienceYears(entity.getMaxExperienceYears())
            .isActive(entity.getIsActive())
            .displayOrder(entity.getDisplayOrder())
            .stepCount(entity.getSteps().size())
            .build();
    }

    private LadderDTO toLadderDTOFull(CareerLadder entity) {
        LadderDTO dto = toLadderDTO(entity);
        dto.setSteps(entity.getSteps().stream()
            .map(this::toStepDTO)
            .collect(Collectors.toList()));
        return dto;
    }

    private LadderStepDTO toStepDTO(CareerLadderStep entity) {
        return LadderStepDTO.builder()
            .id(entity.getId())
            .ladderId(entity.getLadder().getId())
            .ladderName(entity.getLadder().getName())
            .name(entity.getName())
            .description(entity.getDescription())
            .stepOrder(entity.getStepOrder())
            .minDurationMonths(entity.getMinDurationMonths())
            .salaryRangeMin(entity.getSalaryRangeMin())
            .salaryRangeMax(entity.getSalaryRangeMax())
            .isEntryPoint(entity.getIsEntryPoint())
            .isTerminal(entity.getIsTerminal())
            .employeeCount(stepRepository.countEmployeesByStepId(entity.getId()).intValue())
            .build();
    }

    private LadderStepDTO toStepDTOFull(CareerLadderStep entity) {
        LadderStepDTO dto = toStepDTO(entity);
        dto.setRequiredCompetencies(entity.getRequiredCompetencies().stream()
            .map(lsc -> StepCompetencyDTO.builder()
                .id(lsc.getId())
                .competencyId(lsc.getCompetency().getId())
                .competencyCode(lsc.getCompetency().getCode())
                .competencyName(lsc.getCompetency().getName())
                .requiredLevel(lsc.getRequiredLevel())
                .isMandatory(lsc.getIsMandatory())
                .weight(lsc.getWeight())
                .build())
            .collect(Collectors.toList()));
        return dto;
    }

    private EmployeeCareerPositionDTO toPositionDTO(EmployeeCareerPosition entity) {
        return EmployeeCareerPositionDTO.builder()
            .id(entity.getId())
            .employeeId(entity.getEmployee().getId())
            .employeeName(entity.getEmployee().getFirstName() + " " + entity.getEmployee().getLastName())
            .employeeMatricule(entity.getEmployee().getEmployeeNumber())
            .ladderId(entity.getLadder().getId())
            .ladderName(entity.getLadder().getName())
            .currentStepId(entity.getCurrentStep().getId())
            .currentStepName(entity.getCurrentStep().getName())
            .currentStepOrder(entity.getCurrentStep().getStepOrder())
            .startDate(entity.getStartDate())
            .adequacyScore(entity.getAdequacyScore())
            .tripleScore(entity.getTripleScore())
            .promotionEligible(entity.getPromotionEligible())
            .gapsCount(entity.getGapsCount())
            .lastEvaluationDate(entity.getLastEvaluationDate())
            .competencyGaps(entity.getCompetencyGaps())
            .build();
    }

    private ProgressionHistoryDTO toHistoryDTO(CareerProgressionHistory entity) {
        return ProgressionHistoryDTO.builder()
            .id(entity.getId())
            .employeeId(entity.getEmployee().getId())
            .employeeName(entity.getEmployee().getFirstName() + " " + entity.getEmployee().getLastName())
            .fromStepId(entity.getFromStep() != null ? entity.getFromStep().getId() : null)
            .fromStepName(entity.getFromStep() != null ? entity.getFromStep().getName() : null)
            .toStepId(entity.getToStep().getId())
            .toStepName(entity.getToStep().getName())
            .progressionDate(entity.getProgressionDate())
            .progressionType(entity.getProgressionType().name())
            .justification(entity.getJustification())
            .validatedById(entity.getValidatedBy() != null ? entity.getValidatedBy().getId() : null)
            .validatedByName(entity.getValidatedBy() != null ? 
                entity.getValidatedBy().getFirstName() + " " + entity.getValidatedBy().getLastName() : null)
            .validationDate(entity.getValidationDate())
            .scoresSnapshot(entity.getScoresSnapshot())
            .build();
    }
}
