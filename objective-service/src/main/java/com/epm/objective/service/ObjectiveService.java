package com.epm.objective.service;

import com.epm.common.exception.*;
import com.epm.objective.dto.*;
import com.epm.objective.entity.*;
import com.epm.objective.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ObjectiveService {

    private final ObjectiveCycleRepository cycleRepository;
    private final ObjectiveRepository objectiveRepository;
    private final KeyResultRepository keyResultRepository;
    private final ObjectiveProgressRepository progressRepository;
    private final ObjectiveTemplateRepository templateRepository;
    private final KeyResultUpdateRepository keyResultUpdateRepository;

    // ========================================
    // CYCLE MANAGEMENT
    // ========================================
    
    @Cacheable(value = "cycles", key = "#id")
    @Transactional(readOnly = true)
    public ObjectiveCycleDTO getCycleById(UUID id) {
        ObjectiveCycle cycle = cycleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cycle", "id", id));
        return mapCycleToDTO(cycle);
    }
    
    @Transactional(readOnly = true)
    public Page<ObjectiveCycleDTO> getAllCycles(UUID organizationId, Pageable pageable) {
        Page<ObjectiveCycle> cycles = organizationId != null 
            ? cycleRepository.findByOrganizationId(organizationId, pageable)
            : cycleRepository.findAll(pageable);
        return cycles.map(this::mapCycleToDTO);
    }
    
    @Transactional(readOnly = true)
    public List<ObjectiveCycleDTO> getActiveCycles(UUID organizationId) {
        return cycleRepository.findActiveCycles(organizationId, LocalDate.now()).stream()
            .map(this::mapCycleToDTO)
            .collect(Collectors.toList());
    }
    
    @CacheEvict(value = "cycles", allEntries = true)
    public ObjectiveCycleDTO createCycle(ObjectiveCycleCreateDTO dto) {
        validateCycleDates(dto);
        
        ObjectiveCycle cycle = ObjectiveCycle.builder()
            .name(dto.getName())
            .description(dto.getDescription())
            .year(dto.getYear())
            .period(CyclePeriod.valueOf(dto.getPeriod()))
            .startDate(dto.getStartDate())
            .endDate(dto.getEndDate())
            .definitionStartDate(dto.getDefinitionStartDate())
            .definitionEndDate(dto.getDefinitionEndDate())
            .midtermReviewDate(dto.getMidtermReviewDate())
            .finalReviewDate(dto.getFinalReviewDate())
            .organizationId(dto.getOrganizationId())
            .departmentId(dto.getDepartmentId())
            .minObjectives(dto.getMinObjectives() != null ? dto.getMinObjectives() : 3)
            .maxObjectives(dto.getMaxObjectives() != null ? dto.getMaxObjectives() : 7)
            .weightTotalRequired(dto.getWeightTotalRequired() != null ? dto.getWeightTotalRequired() : 100)
            .allowCascade(dto.getAllowCascade() != null ? dto.getAllowCascade() : true)
            .requireSmartValidation(dto.getRequireSmartValidation() != null ? dto.getRequireSmartValidation() : true)
            .settings(dto.getSettings())
            .status(CycleStatus.DRAFT)
            .build();
        
        cycle = cycleRepository.save(cycle);
        log.info("Created objective cycle: {} for year {}", cycle.getName(), cycle.getYear());
        return mapCycleToDTO(cycle);
    }
    
    @CacheEvict(value = "cycles", key = "#id")
    public ObjectiveCycleDTO updateCycleStatus(UUID id, String newStatus) {
        ObjectiveCycle cycle = cycleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cycle", "id", id));
        
        CycleStatus status = CycleStatus.valueOf(newStatus);
        validateCycleStatusTransition(cycle.getStatus(), status);
        
        cycle.setStatus(status);
        cycle = cycleRepository.save(cycle);
        log.info("Updated cycle {} status to {}", id, status);
        return mapCycleToDTO(cycle);
    }
    
    // ========================================
    // OBJECTIVE MANAGEMENT
    // ========================================
    
    @Cacheable(value = "objectives", key = "#id")
    @Transactional(readOnly = true)
    public ObjectiveDTO getObjectiveById(UUID id) {
        Objective objective = objectiveRepository.findByIdWithDetails(id)
            .orElseThrow(() -> new ResourceNotFoundException("Objective", "id", id));
        return mapObjectiveToDTO(objective);
    }
    
    @Transactional(readOnly = true)
    public Page<ObjectiveDTO> getObjectivesByCycle(UUID cycleId, Pageable pageable) {
        return objectiveRepository.findByCycleId(cycleId, pageable)
            .map(this::mapObjectiveToDTO);
    }
    
    @Transactional(readOnly = true)
    public List<ObjectiveDTO> getEmployeeObjectives(UUID employeeId, UUID cycleId) {
        return objectiveRepository.findByEmployeeIdAndCycleId(employeeId, cycleId).stream()
            .map(this::mapObjectiveToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ObjectiveDTO> getTeamObjectives(UUID managerId, UUID cycleId) {
        return objectiveRepository.findByManagerIdAndCycleId(managerId, cycleId).stream()
            .map(this::mapObjectiveToDTO)
            .collect(Collectors.toList());
    }
    
    @CacheEvict(value = {"objectives", "employee-objectives"}, allEntries = true)
    public ObjectiveDTO createObjective(ObjectiveCreateDTO dto) {
        ObjectiveCycle cycle = cycleRepository.findById(dto.getCycleId())
            .orElseThrow(() -> new ResourceNotFoundException("Cycle", "id", dto.getCycleId()));
        
        // Validate cycle is open for definition
        validateCycleOpenForDefinition(cycle);
        
        // Validate employee objective count
        validateEmployeeObjectiveCount(dto.getEmployeeId(), cycle);
        
        Objective parentObjective = null;
        int cascadeLevel = 0;
        if (dto.getParentObjectiveId() != null) {
            parentObjective = objectiveRepository.findById(dto.getParentObjectiveId())
                .orElseThrow(() -> new ResourceNotFoundException("Objective", "id", dto.getParentObjectiveId()));
            cascadeLevel = parentObjective.getCascadeLevel() + 1;
        }
        
        Objective objective = Objective.builder()
            .cycle(cycle)
            .employeeId(dto.getEmployeeId())
            .title(dto.getTitle())
            .description(dto.getDescription())
            .type(ObjectiveType.valueOf(dto.getType()))
            .category(ObjectiveCategory.valueOf(dto.getCategory()))
            .weight(dto.getWeight())
            .dueDate(dto.getDueDate())
            .managerId(dto.getManagerId())
            .parentObjective(parentObjective)
            .cascadeWeight(dto.getCascadeWeight())
            .cascadeLevel(cascadeLevel)
            .status(ObjectiveStatus.DRAFT)
            // SMART criteria
            .isSpecific(dto.getIsSpecific())
            .specificDetails(dto.getSpecificDetails())
            .isMeasurable(dto.getIsMeasurable())
            .measureType(dto.getMeasureType() != null ? MeasureType.valueOf(dto.getMeasureType()) : null)
            .targetValue(dto.getTargetValue())
            .targetUnit(dto.getTargetUnit())
            .baselineValue(dto.getBaselineValue())
            .isAchievable(dto.getIsAchievable())
            .achievableJustification(dto.getAchievableJustification())
            .isRelevant(dto.getIsRelevant())
            .relevantAlignment(dto.getRelevantAlignment())
            .isTimeBound(dto.getDueDate() != null)
            .currentValue(dto.getBaselineValue())
            .progressPercentage(0)
            .metadata(dto.getMetadata())
            .build();
        
        objective = objectiveRepository.save(objective);
        
        // Create key results if provided
        if (dto.getKeyResults() != null && !dto.getKeyResults().isEmpty()) {
            createKeyResults(objective, dto.getKeyResults());
        }
        
        log.info("Created objective: {} for employee {}", objective.getTitle(), dto.getEmployeeId());
        return mapObjectiveToDTO(objective);
    }
    
    @CacheEvict(value = {"objectives", "employee-objectives"}, allEntries = true)
    public ObjectiveDTO updateObjective(UUID id, ObjectiveUpdateDTO dto) {
        Objective objective = objectiveRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Objective", "id", id));
        
        if (dto.getTitle() != null) objective.setTitle(dto.getTitle());
        if (dto.getDescription() != null) objective.setDescription(dto.getDescription());
        if (dto.getWeight() != null) objective.setWeight(dto.getWeight());
        if (dto.getDueDate() != null) {
            objective.setDueDate(dto.getDueDate());
            objective.setIsTimeBound(true);
        }
        
        // Update SMART criteria
        if (dto.getIsSpecific() != null) objective.setIsSpecific(dto.getIsSpecific());
        if (dto.getSpecificDetails() != null) objective.setSpecificDetails(dto.getSpecificDetails());
        if (dto.getIsMeasurable() != null) objective.setIsMeasurable(dto.getIsMeasurable());
        if (dto.getMeasureType() != null) objective.setMeasureType(MeasureType.valueOf(dto.getMeasureType()));
        if (dto.getTargetValue() != null) objective.setTargetValue(dto.getTargetValue());
        if (dto.getTargetUnit() != null) objective.setTargetUnit(dto.getTargetUnit());
        if (dto.getIsAchievable() != null) objective.setIsAchievable(dto.getIsAchievable());
        if (dto.getAchievableJustification() != null) objective.setAchievableJustification(dto.getAchievableJustification());
        if (dto.getIsRelevant() != null) objective.setIsRelevant(dto.getIsRelevant());
        if (dto.getRelevantAlignment() != null) objective.setRelevantAlignment(dto.getRelevantAlignment());
        
        objective = objectiveRepository.save(objective);
        log.info("Updated objective: {}", id);
        return mapObjectiveToDTO(objective);
    }
    
    @CacheEvict(value = {"objectives", "employee-objectives"}, allEntries = true)
    public ObjectiveDTO submitForValidation(UUID id) {
        Objective objective = objectiveRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Objective", "id", id));
        
        // Validate SMART score if required
        ObjectiveCycle cycle = objective.getCycle();
        if (Boolean.TRUE.equals(cycle.getRequireSmartValidation()) && objective.getSmartScore() < 5) {
            throw new BusinessRuleException("Objective must meet all SMART criteria before submission");
        }
        
        objective.setStatus(ObjectiveStatus.PENDING_VALIDATION);
        objective = objectiveRepository.save(objective);
        log.info("Objective {} submitted for validation", id);
        return mapObjectiveToDTO(objective);
    }
    
    @CacheEvict(value = {"objectives", "employee-objectives"}, allEntries = true)
    public ObjectiveDTO validateObjective(UUID id, UUID validatorId, boolean approved, String comment) {
        Objective objective = objectiveRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Objective", "id", id));
        
        if (objective.getStatus() != ObjectiveStatus.PENDING_VALIDATION) {
            throw new BusinessRuleException("Objective is not pending validation");
        }
        
        if (approved) {
            objective.setStatus(ObjectiveStatus.VALIDATED);
            objective.setValidatedBy(validatorId);
            objective.setValidatedAt(LocalDateTime.now());
            objective.setValidationComment(comment);
        } else {
            objective.setStatus(ObjectiveStatus.DRAFT);
            objective.setRejectedReason(comment);
        }
        
        objective = objectiveRepository.save(objective);
        log.info("Objective {} {} by {}", id, approved ? "validated" : "rejected", validatorId);
        return mapObjectiveToDTO(objective);
    }
    
    // ========================================
    // PROGRESS TRACKING
    // ========================================
    
    @CacheEvict(value = "objectives", key = "#objectiveId")
    public ObjectiveDTO updateProgress(UUID objectiveId, ProgressUpdateDTO dto) {
        Objective objective = objectiveRepository.findById(objectiveId)
            .orElseThrow(() -> new ResourceNotFoundException("Objective", "id", objectiveId));
        
        // Record progress history
        ObjectiveProgress progress = ObjectiveProgress.builder()
            .objective(objective)
            .progressDate(LocalDate.now())
            .previousValue(objective.getCurrentValue())
            .currentValue(dto.getCurrentValue())
            .previousPercentage(objective.getProgressPercentage())
            .currentPercentage(dto.getProgressPercentage())
            .progressType(ProgressType.valueOf(dto.getProgressType()))
            .comment(dto.getComment())
            .updatedBy(dto.getUpdatedBy())
            .evidenceUrl(dto.getEvidenceUrl())
            .attachments(dto.getAttachments())
            .build();
        progressRepository.save(progress);
        
        // Update objective
        objective.setCurrentValue(dto.getCurrentValue());
        objective.setProgressPercentage(dto.getProgressPercentage());
        updateObjectiveStatus(objective);
        
        objective = objectiveRepository.save(objective);
        
        // Cascade update to parent if exists
        if (objective.getParentObjective() != null) {
            updateParentProgress(objective.getParentObjective());
        }
        
        log.info("Updated progress for objective {}: {}%", objectiveId, dto.getProgressPercentage());
        return mapObjectiveToDTO(objective);
    }
    
    private void updateParentProgress(Objective parent) {
        List<Objective> children = objectiveRepository.findByParentObjectiveId(parent.getId());
        if (children.isEmpty()) return;
        
        int totalWeight = children.stream()
            .mapToInt(c -> c.getCascadeWeight() != null ? c.getCascadeWeight() : 100)
            .sum();
        
        int weightedProgress = children.stream()
            .mapToInt(c -> {
                int weight = c.getCascadeWeight() != null ? c.getCascadeWeight() : 100;
                return c.getProgressPercentage() * weight;
            })
            .sum();
        
        int aggregatedProgress = totalWeight > 0 ? weightedProgress / totalWeight : 0;
        parent.setProgressPercentage(aggregatedProgress);
        updateObjectiveStatus(parent);
        objectiveRepository.save(parent);
        
        // Recursive cascade
        if (parent.getParentObjective() != null) {
            updateParentProgress(parent.getParentObjective());
        }
    }
    
    private void updateObjectiveStatus(Objective objective) {
        int progress = objective.getProgressPercentage();
        LocalDate dueDate = objective.getDueDate();
        LocalDate today = LocalDate.now();
        
        if (progress >= 100) {
            objective.setStatus(progress > 100 ? ObjectiveStatus.EXCEEDED : ObjectiveStatus.COMPLETED);
        } else if (dueDate != null && today.isAfter(dueDate)) {
            objective.setStatus(ObjectiveStatus.NOT_ACHIEVED);
        } else if (progress >= 70) {
            objective.setStatus(ObjectiveStatus.ON_TRACK);
        } else if (dueDate != null) {
            long totalDays = java.time.temporal.ChronoUnit.DAYS.between(
                objective.getCycle().getStartDate(), dueDate);
            long elapsedDays = java.time.temporal.ChronoUnit.DAYS.between(
                objective.getCycle().getStartDate(), today);
            int expectedProgress = totalDays > 0 ? (int) (elapsedDays * 100 / totalDays) : 0;
            
            if (progress < expectedProgress - 20) {
                objective.setStatus(ObjectiveStatus.BEHIND);
            } else if (progress < expectedProgress - 10) {
                objective.setStatus(ObjectiveStatus.AT_RISK);
            } else {
                objective.setStatus(ObjectiveStatus.IN_PROGRESS);
            }
        } else {
            objective.setStatus(ObjectiveStatus.IN_PROGRESS);
        }
    }
    
    // ========================================
    // KEY RESULTS
    // ========================================
    
    public KeyResultDTO createKeyResult(UUID objectiveId, KeyResultCreateDTO dto) {
        Objective objective = objectiveRepository.findById(objectiveId)
            .orElseThrow(() -> new ResourceNotFoundException("Objective", "id", objectiveId));
        
        KeyResult keyResult = KeyResult.builder()
            .objective(objective)
            .title(dto.getTitle())
            .description(dto.getDescription())
            .measureType(MeasureType.valueOf(dto.getMeasureType()))
            .targetValue(dto.getTargetValue())
            .targetUnit(dto.getTargetUnit())
            .baselineValue(dto.getBaselineValue() != null ? dto.getBaselineValue() : BigDecimal.ZERO)
            .currentValue(BigDecimal.ZERO)
            .weight(dto.getWeight() != null ? dto.getWeight() : 100)
            .dueDate(dto.getDueDate())
            .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
            .status(KeyResultStatus.NOT_STARTED)
            .progressPercentage(0)
            .build();
        
        keyResult = keyResultRepository.save(keyResult);
        log.info("Created key result: {} for objective {}", keyResult.getTitle(), objectiveId);
        return mapKeyResultToDTO(keyResult);
    }
    
    public KeyResultDTO updateKeyResultValue(UUID keyResultId, BigDecimal newValue, UUID updatedBy, String comment) {
        KeyResult keyResult = keyResultRepository.findById(keyResultId)
            .orElseThrow(() -> new ResourceNotFoundException("KeyResult", "id", keyResultId));
        
        // Record update
        KeyResultUpdate update = KeyResultUpdate.builder()
            .keyResult(keyResult)
            .previousValue(keyResult.getCurrentValue())
            .newValue(newValue)
            .updatedBy(updatedBy)
            .comment(comment)
            .updateDate(LocalDate.now())
            .build();
        keyResultUpdateRepository.save(update);
        
        // Update key result
        keyResult.setCurrentValue(newValue);
        keyResult.calculateProgress();
        updateKeyResultStatus(keyResult);
        keyResult = keyResultRepository.save(keyResult);
        
        // Update parent objective progress
        updateObjectiveFromKeyResults(keyResult.getObjective());
        
        log.info("Updated key result {}: {} -> {}", keyResultId, update.getPreviousValue(), newValue);
        return mapKeyResultToDTO(keyResult);
    }
    
    private void updateKeyResultStatus(KeyResult kr) {
        int progress = kr.getProgressPercentage();
        if (progress >= 100) {
            kr.setStatus(progress > 100 ? KeyResultStatus.EXCEEDED : KeyResultStatus.COMPLETED);
        } else if (progress >= 70) {
            kr.setStatus(KeyResultStatus.ON_TRACK);
        } else if (progress > 0) {
            kr.setStatus(KeyResultStatus.IN_PROGRESS);
        } else {
            kr.setStatus(KeyResultStatus.NOT_STARTED);
        }
    }
    
    private void updateObjectiveFromKeyResults(Objective objective) {
        List<KeyResult> keyResults = keyResultRepository.findByObjectiveId(objective.getId());
        if (keyResults.isEmpty()) return;
        
        int totalWeight = keyResults.stream().mapToInt(KeyResult::getWeight).sum();
        int weightedProgress = keyResults.stream()
            .mapToInt(kr -> kr.getProgressPercentage() * kr.getWeight())
            .sum();
        
        int aggregatedProgress = totalWeight > 0 ? weightedProgress / totalWeight : 0;
        objective.setProgressPercentage(aggregatedProgress);
        updateObjectiveStatus(objective);
        objectiveRepository.save(objective);
    }
    
    private void createKeyResults(Objective objective, List<KeyResultCreateDTO> keyResultDtos) {
        int order = 0;
        for (KeyResultCreateDTO dto : keyResultDtos) {
            KeyResult keyResult = KeyResult.builder()
                .objective(objective)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .measureType(MeasureType.valueOf(dto.getMeasureType()))
                .targetValue(dto.getTargetValue())
                .targetUnit(dto.getTargetUnit())
                .baselineValue(dto.getBaselineValue() != null ? dto.getBaselineValue() : BigDecimal.ZERO)
                .currentValue(BigDecimal.ZERO)
                .weight(dto.getWeight() != null ? dto.getWeight() : 100)
                .dueDate(dto.getDueDate())
                .sortOrder(order++)
                .status(KeyResultStatus.NOT_STARTED)
                .progressPercentage(0)
                .build();
            keyResultRepository.save(keyResult);
        }
    }
    
    // ========================================
    // TEMPLATES
    // ========================================
    
    @Transactional(readOnly = true)
    public List<ObjectiveTemplateDTO> getTemplates(UUID departmentId, UUID jobFamilyId) {
        List<ObjectiveTemplate> templates;
        if (departmentId != null && jobFamilyId != null) {
            templates = templateRepository.findByDepartmentOrJobFamily(departmentId, jobFamilyId);
        } else if (departmentId != null) {
            templates = templateRepository.findByDepartmentIdAndIsActiveTrue(departmentId);
        } else {
            templates = templateRepository.findByIsActiveTrue();
        }
        return templates.stream().map(this::mapTemplateToDTO).collect(Collectors.toList());
    }
    
    public ObjectiveTemplateDTO createTemplate(ObjectiveTemplateCreateDTO dto) {
        ObjectiveTemplate template = ObjectiveTemplate.builder()
            .name(dto.getName())
            .description(dto.getDescription())
            .category(ObjectiveCategory.valueOf(dto.getCategory()))
            .defaultWeight(dto.getDefaultWeight() != null ? dto.getDefaultWeight() : 20)
            .suggestedMeasureType(dto.getSuggestedMeasureType() != null ? 
                MeasureType.valueOf(dto.getSuggestedMeasureType()) : null)
            .suggestedTargetUnit(dto.getSuggestedTargetUnit())
            .smartGuidance(dto.getSmartGuidance())
            .departmentId(dto.getDepartmentId())
            .jobFamilyId(dto.getJobFamilyId())
            .keyResultSuggestions(dto.getKeyResultSuggestions())
            .isActive(true)
            .build();
        
        template = templateRepository.save(template);
        log.info("Created objective template: {}", template.getName());
        return mapTemplateToDTO(template);
    }
    
    // ========================================
    // DASHBOARD & ANALYTICS
    // ========================================
    
    @Transactional(readOnly = true)
    public ObjectiveDashboardDTO getEmployeeDashboard(UUID employeeId, UUID cycleId) {
        List<Objective> objectives = objectiveRepository.findByEmployeeIdAndCycleId(employeeId, cycleId);
        
        int totalObjectives = objectives.size();
        int completedCount = (int) objectives.stream()
            .filter(o -> o.getStatus() == ObjectiveStatus.COMPLETED || o.getStatus() == ObjectiveStatus.EXCEEDED)
            .count();
        int onTrackCount = (int) objectives.stream()
            .filter(o -> o.getStatus() == ObjectiveStatus.ON_TRACK || o.getStatus() == ObjectiveStatus.IN_PROGRESS)
            .count();
        int atRiskCount = (int) objectives.stream()
            .filter(o -> o.getStatus() == ObjectiveStatus.AT_RISK || o.getStatus() == ObjectiveStatus.BEHIND)
            .count();
        
        // Calculate weighted progress
        int totalWeight = objectives.stream().mapToInt(Objective::getWeight).sum();
        int weightedProgress = objectives.stream()
            .mapToInt(o -> o.getProgressPercentage() * o.getWeight())
            .sum();
        int overallProgress = totalWeight > 0 ? weightedProgress / totalWeight : 0;
        
        // SMART compliance
        int smartCompliantCount = (int) objectives.stream()
            .filter(o -> o.getSmartScore() != null && o.getSmartScore() == 5)
            .count();
        
        return ObjectiveDashboardDTO.builder()
            .employeeId(employeeId)
            .cycleId(cycleId)
            .totalObjectives(totalObjectives)
            .completedCount(completedCount)
            .onTrackCount(onTrackCount)
            .atRiskCount(atRiskCount)
            .overallProgress(overallProgress)
            .smartCompliantCount(smartCompliantCount)
            .objectives(objectives.stream().map(this::mapObjectiveToDTO).collect(Collectors.toList()))
            .build();
    }
    
    @Transactional(readOnly = true)
    public TeamObjectiveDashboardDTO getTeamDashboard(UUID managerId, UUID cycleId) {
        List<Objective> teamObjectives = objectiveRepository.findByManagerIdAndCycleId(managerId, cycleId);
        
        Map<UUID, List<Objective>> byEmployee = teamObjectives.stream()
            .collect(Collectors.groupingBy(Objective::getEmployeeId));
        
        List<EmployeeObjectiveSummaryDTO> employeeSummaries = byEmployee.entrySet().stream()
            .map(entry -> {
                UUID empId = entry.getKey();
                List<Objective> empObjectives = entry.getValue();
                
                int totalWeight = empObjectives.stream().mapToInt(Objective::getWeight).sum();
                int weightedProgress = empObjectives.stream()
                    .mapToInt(o -> o.getProgressPercentage() * o.getWeight())
                    .sum();
                int avgProgress = totalWeight > 0 ? weightedProgress / totalWeight : 0;
                
                int pending = (int) empObjectives.stream()
                    .filter(o -> o.getStatus() == ObjectiveStatus.PENDING_VALIDATION)
                    .count();
                
                return EmployeeObjectiveSummaryDTO.builder()
                    .employeeId(empId)
                    .objectiveCount(empObjectives.size())
                    .averageProgress(avgProgress)
                    .pendingValidation(pending)
                    .build();
            })
            .collect(Collectors.toList());
        
        int teamTotalObjectives = teamObjectives.size();
        int teamAvgProgress = teamObjectives.isEmpty() ? 0 :
            teamObjectives.stream().mapToInt(Objective::getProgressPercentage).sum() / teamTotalObjectives;
        int pendingValidations = (int) teamObjectives.stream()
            .filter(o -> o.getStatus() == ObjectiveStatus.PENDING_VALIDATION)
            .count();
        
        return TeamObjectiveDashboardDTO.builder()
            .managerId(managerId)
            .cycleId(cycleId)
            .teamMemberCount(byEmployee.size())
            .totalObjectives(teamTotalObjectives)
            .averageProgress(teamAvgProgress)
            .pendingValidationCount(pendingValidations)
            .employeeSummaries(employeeSummaries)
            .build();
    }
    
    // ========================================
    // VALIDATION HELPERS
    // ========================================
    
    private void validateCycleDates(ObjectiveCycleCreateDTO dto) {
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BusinessRuleException("End date must be after start date");
        }
        if (dto.getDefinitionEndDate() != null && dto.getDefinitionStartDate() != null &&
            dto.getDefinitionEndDate().isBefore(dto.getDefinitionStartDate())) {
            throw new BusinessRuleException("Definition end date must be after definition start date");
        }
    }
    
    private void validateCycleStatusTransition(CycleStatus current, CycleStatus target) {
        // Define valid transitions
        Map<CycleStatus, Set<CycleStatus>> validTransitions = Map.of(
            CycleStatus.DRAFT, Set.of(CycleStatus.DEFINITION_OPEN),
            CycleStatus.DEFINITION_OPEN, Set.of(CycleStatus.DEFINITION_CLOSED),
            CycleStatus.DEFINITION_CLOSED, Set.of(CycleStatus.IN_PROGRESS, CycleStatus.DEFINITION_OPEN),
            CycleStatus.IN_PROGRESS, Set.of(CycleStatus.MIDTERM_REVIEW),
            CycleStatus.MIDTERM_REVIEW, Set.of(CycleStatus.IN_PROGRESS, CycleStatus.FINAL_REVIEW),
            CycleStatus.FINAL_REVIEW, Set.of(CycleStatus.CLOSED),
            CycleStatus.CLOSED, Set.of(CycleStatus.ARCHIVED)
        );
        
        if (!validTransitions.getOrDefault(current, Set.of()).contains(target)) {
            throw new BusinessRuleException(
                String.format("Invalid status transition from %s to %s", current, target));
        }
    }
    
    private void validateCycleOpenForDefinition(ObjectiveCycle cycle) {
        if (cycle.getStatus() != CycleStatus.DEFINITION_OPEN) {
            throw new BusinessRuleException("Cycle is not open for objective definition");
        }
        LocalDate today = LocalDate.now();
        if (cycle.getDefinitionStartDate() != null && today.isBefore(cycle.getDefinitionStartDate())) {
            throw new BusinessRuleException("Definition period has not started yet");
        }
        if (cycle.getDefinitionEndDate() != null && today.isAfter(cycle.getDefinitionEndDate())) {
            throw new BusinessRuleException("Definition period has ended");
        }
    }
    
    private void validateEmployeeObjectiveCount(UUID employeeId, ObjectiveCycle cycle) {
        long currentCount = objectiveRepository.countByEmployeeIdAndCycleId(employeeId, cycle.getId());
        if (currentCount >= cycle.getMaxObjectives()) {
            throw new BusinessRuleException(
                String.format("Employee already has maximum number of objectives (%d)", cycle.getMaxObjectives()));
        }
    }
    
    public void validateEmployeeObjectivesComplete(UUID employeeId, UUID cycleId) {
        ObjectiveCycle cycle = cycleRepository.findById(cycleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cycle", "id", cycleId));
        
        long count = objectiveRepository.countByEmployeeIdAndCycleId(employeeId, cycleId);
        if (count < cycle.getMinObjectives()) {
            throw new BusinessRuleException(
                String.format("Employee must have at least %d objectives (currently has %d)", 
                    cycle.getMinObjectives(), count));
        }
        
        // Validate total weight
        int totalWeight = objectiveRepository.findByEmployeeIdAndCycleId(employeeId, cycleId).stream()
            .mapToInt(Objective::getWeight)
            .sum();
        if (totalWeight != cycle.getWeightTotalRequired()) {
            throw new BusinessRuleException(
                String.format("Total weight must be %d%% (currently %d%%)", 
                    cycle.getWeightTotalRequired(), totalWeight));
        }
    }
    
    // ========================================
    // MAPPING HELPERS
    // ========================================
    
    private ObjectiveCycleDTO mapCycleToDTO(ObjectiveCycle cycle) {
        return ObjectiveCycleDTO.builder()
            .id(cycle.getId())
            .name(cycle.getName())
            .description(cycle.getDescription())
            .year(cycle.getYear())
            .period(cycle.getPeriod().name())
            .startDate(cycle.getStartDate())
            .endDate(cycle.getEndDate())
            .definitionStartDate(cycle.getDefinitionStartDate())
            .definitionEndDate(cycle.getDefinitionEndDate())
            .midtermReviewDate(cycle.getMidtermReviewDate())
            .finalReviewDate(cycle.getFinalReviewDate())
            .status(cycle.getStatus().name())
            .organizationId(cycle.getOrganizationId())
            .departmentId(cycle.getDepartmentId())
            .minObjectives(cycle.getMinObjectives())
            .maxObjectives(cycle.getMaxObjectives())
            .weightTotalRequired(cycle.getWeightTotalRequired())
            .allowCascade(cycle.getAllowCascade())
            .requireSmartValidation(cycle.getRequireSmartValidation())
            .settings(cycle.getSettings())
            .objectiveCount(cycle.getObjectives() != null ? cycle.getObjectives().size() : 0)
            .createdAt(cycle.getCreatedAt())
            .updatedAt(cycle.getUpdatedAt())
            .build();
    }
    
    private ObjectiveDTO mapObjectiveToDTO(Objective obj) {
        return ObjectiveDTO.builder()
            .id(obj.getId())
            .cycleId(obj.getCycle().getId())
            .employeeId(obj.getEmployeeId())
            .title(obj.getTitle())
            .description(obj.getDescription())
            .type(obj.getType().name())
            .category(obj.getCategory().name())
            .weight(obj.getWeight())
            .dueDate(obj.getDueDate())
            .status(obj.getStatus().name())
            // SMART
            .isSpecific(obj.getIsSpecific())
            .specificDetails(obj.getSpecificDetails())
            .isMeasurable(obj.getIsMeasurable())
            .measureType(obj.getMeasureType() != null ? obj.getMeasureType().name() : null)
            .targetValue(obj.getTargetValue())
            .targetUnit(obj.getTargetUnit())
            .baselineValue(obj.getBaselineValue())
            .isAchievable(obj.getIsAchievable())
            .achievableJustification(obj.getAchievableJustification())
            .isRelevant(obj.getIsRelevant())
            .relevantAlignment(obj.getRelevantAlignment())
            .isTimeBound(obj.getIsTimeBound())
            .smartScore(obj.getSmartScore())
            // Progress
            .currentValue(obj.getCurrentValue())
            .progressPercentage(obj.getProgressPercentage())
            // Cascade
            .parentObjectiveId(obj.getParentObjective() != null ? obj.getParentObjective().getId() : null)
            .cascadeWeight(obj.getCascadeWeight())
            .cascadeLevel(obj.getCascadeLevel())
            .childObjectiveCount(obj.getChildObjectives() != null ? obj.getChildObjectives().size() : 0)
            // Validation
            .managerId(obj.getManagerId())
            .validatedBy(obj.getValidatedBy())
            .validatedAt(obj.getValidatedAt())
            .validationComment(obj.getValidationComment())
            .rejectedReason(obj.getRejectedReason())
            // Key Results
            .keyResults(obj.getKeyResults() != null ? 
                obj.getKeyResults().stream().map(this::mapKeyResultToDTO).collect(Collectors.toList()) : 
                List.of())
            .keyResultCount(obj.getKeyResults() != null ? obj.getKeyResults().size() : 0)
            .metadata(obj.getMetadata())
            .createdAt(obj.getCreatedAt())
            .updatedAt(obj.getUpdatedAt())
            .build();
    }
    
    private KeyResultDTO mapKeyResultToDTO(KeyResult kr) {
        return KeyResultDTO.builder()
            .id(kr.getId())
            .objectiveId(kr.getObjective().getId())
            .title(kr.getTitle())
            .description(kr.getDescription())
            .measureType(kr.getMeasureType().name())
            .targetValue(kr.getTargetValue())
            .targetUnit(kr.getTargetUnit())
            .baselineValue(kr.getBaselineValue())
            .currentValue(kr.getCurrentValue())
            .weight(kr.getWeight())
            .progressPercentage(kr.getProgressPercentage())
            .dueDate(kr.getDueDate())
            .status(kr.getStatus().name())
            .sortOrder(kr.getSortOrder())
            .updateCount(kr.getUpdates() != null ? kr.getUpdates().size() : 0)
            .createdAt(kr.getCreatedAt())
            .updatedAt(kr.getUpdatedAt())
            .build();
    }
    
    private ObjectiveTemplateDTO mapTemplateToDTO(ObjectiveTemplate tpl) {
        return ObjectiveTemplateDTO.builder()
            .id(tpl.getId())
            .name(tpl.getName())
            .description(tpl.getDescription())
            .category(tpl.getCategory().name())
            .defaultWeight(tpl.getDefaultWeight())
            .suggestedMeasureType(tpl.getSuggestedMeasureType() != null ? tpl.getSuggestedMeasureType().name() : null)
            .suggestedTargetUnit(tpl.getSuggestedTargetUnit())
            .smartGuidance(tpl.getSmartGuidance())
            .departmentId(tpl.getDepartmentId())
            .jobFamilyId(tpl.getJobFamilyId())
            .keyResultSuggestions(tpl.getKeyResultSuggestions())
            .isActive(tpl.getIsActive())
            .build();
    }
}
