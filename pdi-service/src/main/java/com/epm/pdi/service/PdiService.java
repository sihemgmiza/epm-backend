package com.epm.pdi.service;

import com.epm.common.exception.*;
import com.epm.pdi.dto.*;
import com.epm.pdi.entity.*;
import com.epm.pdi.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PdiService {

    private final DevelopmentPlanRepository planRepository;
    private final DevelopmentActionRepository actionRepository;
    private final ActionProgressRepository progressRepository;
    private final DevelopmentObjectiveRepository objectiveRepository;
    private final TrainingRepository trainingRepository;
    private final TrainingSessionRepository sessionRepository;
    private final TrainingRegistrationRepository registrationRepository;

    // ========================================
    // DEVELOPMENT PLAN MANAGEMENT
    // ========================================
    
    @Cacheable(value = "plans", key = "#id")
    @Transactional(readOnly = true)
    public DevelopmentPlanDTO getPlanById(UUID id) {
        DevelopmentPlan plan = planRepository.findByIdWithActions(id)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan", "id", id));
        return mapPlanToDTO(plan);
    }
    
    @Transactional(readOnly = true)
    public DevelopmentPlanDTO getEmployeePlan(UUID employeeId, Integer year) {
        DevelopmentPlan plan = planRepository.findByEmployeeIdAndYear(employeeId, year)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan",
                "employeeId+year", employeeId + "+" + year));
        return mapPlanToDTO(plan);
    }
    
    @Transactional(readOnly = true)
    public List<DevelopmentPlanDTO> getEmployeePlans(UUID employeeId) {
        return planRepository.findByEmployeeIdOrderByYearDesc(employeeId).stream()
            .map(this::mapPlanToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<DevelopmentPlanDTO> getTeamPlans(UUID managerId, Integer year) {
        return planRepository.findByManagerIdAndYear(managerId, year).stream()
            .map(this::mapPlanToDTO)
            .collect(Collectors.toList());
    }
    
    @CacheEvict(value = "plans", allEntries = true)
    public DevelopmentPlanDTO createPlan(DevelopmentPlanCreateDTO dto) {
        // Check if plan already exists for this year
        planRepository.findByEmployeeIdAndYear(dto.getEmployeeId(), dto.getYear())
            .ifPresent(p -> {
                throw new BusinessRuleException("Development plan already exists for year " + dto.getYear());
            });
        
        DevelopmentPlan plan = DevelopmentPlan.builder()
            .employeeId(dto.getEmployeeId())
            .title(dto.getTitle())
            .description(dto.getDescription())
            .year(dto.getYear())
            .startDate(dto.getStartDate())
            .endDate(dto.getEndDate())
            .planType(PlanType.valueOf(dto.getPlanType()))
            .managerId(dto.getManagerId())
            .hrPartnerId(dto.getHrPartnerId())
            .totalBudget(dto.getTotalBudget())
            .budgetCurrency(dto.getBudgetCurrency() != null ? dto.getBudgetCurrency() : "EUR")
            .interviewId(dto.getInterviewId())
            .careerPositionId(dto.getCareerPositionId())
            .status(PlanStatus.DRAFT)
            .spentBudget(BigDecimal.ZERO)
            .overallProgress(0)
            .metadata(dto.getMetadata())
            .build();
        
        plan = planRepository.save(plan);
        
        // Create actions if provided
        if (dto.getActions() != null) {
            for (DevelopmentActionCreateDTO actionDto : dto.getActions()) {
                createAction(plan.getId(), actionDto);
            }
        }
        
        // Create objectives if provided
        if (dto.getObjectives() != null) {
            for (DevelopmentObjectiveCreateDTO objDto : dto.getObjectives()) {
                createObjective(plan.getId(), objDto);
            }
        }
        
        log.info("Created development plan {} for employee {} year {}", 
            plan.getId(), dto.getEmployeeId(), dto.getYear());
        return getPlanById(plan.getId());
    }
    
    @CacheEvict(value = "plans", key = "#id")
    public DevelopmentPlanDTO updatePlan(UUID id, DevelopmentPlanUpdateDTO dto) {
        DevelopmentPlan plan = planRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan", "id", id));
        
        if (dto.getTitle() != null) plan.setTitle(dto.getTitle());
        if (dto.getDescription() != null) plan.setDescription(dto.getDescription());
        if (dto.getStartDate() != null) plan.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) plan.setEndDate(dto.getEndDate());
        if (dto.getManagerId() != null) plan.setManagerId(dto.getManagerId());
        if (dto.getHrPartnerId() != null) plan.setHrPartnerId(dto.getHrPartnerId());
        if (dto.getTotalBudget() != null) plan.setTotalBudget(dto.getTotalBudget());
        if (dto.getBudgetCurrency() != null) plan.setBudgetCurrency(dto.getBudgetCurrency());
        if (dto.getMetadata() != null) plan.setMetadata(dto.getMetadata());
        
        plan = planRepository.save(plan);
        log.info("Updated development plan {}", id);
        return mapPlanToDTO(plan);
    }
    
    @CacheEvict(value = "plans", key = "#id")
    public DevelopmentPlanDTO submitPlan(UUID id) {
        DevelopmentPlan plan = planRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan", "id", id));
        
        if (plan.getStatus() != PlanStatus.DRAFT) {
            throw new BusinessRuleException("Only draft plans can be submitted");
        }
        
        // Validate plan has at least one action
        if (plan.getActions() == null || plan.getActions().isEmpty()) {
            throw new BusinessRuleException("Plan must have at least one development action");
        }
        
        plan.setStatus(PlanStatus.SUBMITTED);
        plan.setSubmittedAt(LocalDateTime.now());
        plan = planRepository.save(plan);
        
        log.info("Submitted development plan {} for validation", id);
        return mapPlanToDTO(plan);
    }
    
    @CacheEvict(value = "plans", key = "#id")
    public DevelopmentPlanDTO validatePlan(UUID id, UUID validatorId, boolean approved, String comment) {
        DevelopmentPlan plan = planRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan", "id", id));
        
        if (plan.getStatus() != PlanStatus.SUBMITTED) {
            throw new BusinessRuleException("Only submitted plans can be validated");
        }
        
        if (approved) {
            plan.setStatus(PlanStatus.VALIDATED);
            plan.setValidatedBy(validatorId);
            plan.setValidatedAt(LocalDateTime.now());
            plan.setValidationComment(comment);
        } else {
            plan.setStatus(PlanStatus.DRAFT);
            plan.setValidationComment(comment);
        }
        
        plan = planRepository.save(plan);
        log.info("Plan {} {} by {}", id, approved ? "validated" : "rejected", validatorId);
        return mapPlanToDTO(plan);
    }
    
    @CacheEvict(value = "plans", key = "#id")
    public DevelopmentPlanDTO startPlan(UUID id) {
        DevelopmentPlan plan = planRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan", "id", id));
        
        if (plan.getStatus() != PlanStatus.VALIDATED) {
            throw new BusinessRuleException("Only validated plans can be started");
        }
        
        plan.setStatus(PlanStatus.IN_PROGRESS);
        plan = planRepository.save(plan);
        log.info("Started development plan {}", id);
        return mapPlanToDTO(plan);
    }

    // ========================================
    // DEVELOPMENT ACTION MANAGEMENT
    // ========================================
    
    public DevelopmentActionDTO createAction(UUID planId, DevelopmentActionCreateDTO dto) {
        DevelopmentPlan plan = planRepository.findById(planId)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan", "id", planId));
        
        DevelopmentAction action = DevelopmentAction.builder()
            .plan(plan)
            .title(dto.getTitle())
            .description(dto.getDescription())
            .actionType(ActionType.valueOf(dto.getActionType()))
            .priority(dto.getPriority() != null ? ActionPriority.valueOf(dto.getPriority()) : ActionPriority.MEDIUM)
            .plannedStartDate(dto.getPlannedStartDate())
            .plannedEndDate(dto.getPlannedEndDate())
            .weight(dto.getWeight() != null ? dto.getWeight() : 100)
            .estimatedCost(dto.getEstimatedCost())
            .trainingId(dto.getTrainingId())
            .trainingProvider(dto.getTrainingProvider())
            .trainingDurationHours(dto.getTrainingDurationHours())
            .competencyId(dto.getCompetencyId())
            .targetLevel(dto.getTargetLevel())
            .currentLevel(dto.getCurrentLevel())
            .requiresValidation(dto.getRequiresValidation() != null ? dto.getRequiresValidation() : true)
            .status(ActionStatus.NOT_STARTED)
            .progress(0)
            .resources(dto.getResources())
            .build();
        
        action = actionRepository.save(action);
        
        // Recalculate plan progress
        plan.recalculateProgress();
        planRepository.save(plan);
        
        log.info("Created development action {} for plan {}", action.getId(), planId);
        return mapActionToDTO(action);
    }
    
    @CacheEvict(value = "plans", allEntries = true)
    public DevelopmentActionDTO updateActionProgress(UUID actionId, ActionProgressUpdateDTO dto) {
        DevelopmentAction action = actionRepository.findById(actionId)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentAction", "id", actionId));
        
        // Record progress history
        ActionProgress progress = ActionProgress.builder()
            .action(action)
            .progressDate(LocalDate.now())
            .previousProgress(action.getProgress())
            .newProgress(dto.getProgress())
            .previousStatus(action.getStatus())
            .newStatus(dto.getStatus() != null ? ActionStatus.valueOf(dto.getStatus()) : action.getStatus())
            .comment(dto.getComment())
            .updatedBy(dto.getUpdatedBy())
            .evidenceUrl(dto.getEvidenceUrl())
            .build();
        progressRepository.save(progress);
        
        // Update action
        action.setProgress(dto.getProgress());
        if (dto.getStatus() != null) {
            action.setStatus(ActionStatus.valueOf(dto.getStatus()));
        }
        if (dto.getActualStartDate() != null) action.setActualStartDate(dto.getActualStartDate());
        if (dto.getActualEndDate() != null) action.setActualEndDate(dto.getActualEndDate());
        if (dto.getActualCost() != null) action.setActualCost(dto.getActualCost());
        if (dto.getEvidenceUrl() != null) action.setEvidenceUrl(dto.getEvidenceUrl());
        if (dto.getCertificationObtained() != null) {
            action.setCertificationObtained(dto.getCertificationObtained());
            action.setCertificationName(dto.getCertificationName());
            action.setCertificationDate(dto.getCertificationDate());
        }
        
        // Auto-complete if progress = 100
        if (dto.getProgress() >= 100 && action.getStatus() != ActionStatus.COMPLETED) {
            action.setStatus(ActionStatus.COMPLETED);
            action.setProgress(100);
            if (action.getActualEndDate() == null) {
                action.setActualEndDate(LocalDate.now());
            }
        }
        
        action = actionRepository.save(action);
        
        // Update plan progress and budget
        DevelopmentPlan plan = action.getPlan();
        plan.recalculateProgress();
        if (dto.getActualCost() != null) {
            recalculatePlanBudget(plan);
        }
        planRepository.save(plan);
        
        log.info("Updated action {} progress to {}%", actionId, dto.getProgress());
        return mapActionToDTO(action);
    }
    
    public DevelopmentActionDTO validateAction(UUID actionId, UUID validatorId) {
        DevelopmentAction action = actionRepository.findById(actionId)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentAction", "id", actionId));
        
        if (action.getStatus() != ActionStatus.COMPLETED) {
            throw new BusinessRuleException("Only completed actions can be validated");
        }
        
        action.setValidatedBy(validatorId);
        action.setValidatedAt(LocalDateTime.now());
        action = actionRepository.save(action);
        
        log.info("Validated action {} by {}", actionId, validatorId);
        return mapActionToDTO(action);
    }
    
    private void recalculatePlanBudget(DevelopmentPlan plan) {
        BigDecimal spent = plan.getActions().stream()
            .map(DevelopmentAction::getActualCost)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        plan.setSpentBudget(spent);
    }

    // ========================================
    // DEVELOPMENT OBJECTIVE MANAGEMENT
    // ========================================
    
    public DevelopmentObjectiveDTO createObjective(UUID planId, DevelopmentObjectiveCreateDTO dto) {
        DevelopmentPlan plan = planRepository.findById(planId)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentPlan", "id", planId));
        
        DevelopmentObjective objective = DevelopmentObjective.builder()
            .plan(plan)
            .title(dto.getTitle())
            .description(dto.getDescription())
            .objectiveType(DevelopmentObjectiveType.valueOf(dto.getObjectiveType()))
            .targetDate(dto.getTargetDate())
            .competencyId(dto.getCompetencyId())
            .targetCompetencyLevel(dto.getTargetCompetencyLevel())
            .careerStepId(dto.getCareerStepId())
            .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
            .isAchieved(false)
            .build();
        
        objective = objectiveRepository.save(objective);
        log.info("Created development objective {} for plan {}", objective.getId(), planId);
        return mapObjectiveToDTO(objective);
    }
    
    public DevelopmentObjectiveDTO markObjectiveAchieved(UUID objectiveId) {
        DevelopmentObjective objective = objectiveRepository.findById(objectiveId)
            .orElseThrow(() -> new ResourceNotFoundException("DevelopmentObjective", "id", objectiveId));
        
        objective.setIsAchieved(true);
        objective.setAchievedDate(LocalDate.now());
        objective = objectiveRepository.save(objective);
        
        log.info("Marked objective {} as achieved", objectiveId);
        return mapObjectiveToDTO(objective);
    }

    // ========================================
    // TRAINING MANAGEMENT
    // ========================================
    
    @Transactional(readOnly = true)
    public Page<TrainingDTO> getTrainings(Pageable pageable) {
        return trainingRepository.findByIsActiveTrue(pageable)
            .map(this::mapTrainingToDTO);
    }
    
    @Transactional(readOnly = true)
    public List<TrainingDTO> searchTrainings(String keyword) {
        return trainingRepository.searchByKeyword(keyword).stream()
            .map(this::mapTrainingToDTO)
            .collect(Collectors.toList());
    }
    
    public TrainingDTO createTraining(TrainingCreateDTO dto) {
        Training training = Training.builder()
            .title(dto.getTitle())
            .description(dto.getDescription())
            .trainingType(TrainingType.valueOf(dto.getTrainingType()))
            .deliveryMode(dto.getDeliveryMode() != null ? DeliveryMode.valueOf(dto.getDeliveryMode()) : DeliveryMode.IN_PERSON)
            .providerName(dto.getProviderName())
            .providerUrl(dto.getProviderUrl())
            .durationHours(dto.getDurationHours())
            .durationDays(dto.getDurationDays())
            .cost(dto.getCost())
            .currency(dto.getCurrency() != null ? dto.getCurrency() : "EUR")
            .isCertification(dto.getIsCertification() != null ? dto.getIsCertification() : false)
            .certificationName(dto.getCertificationName())
            .certificationValidityMonths(dto.getCertificationValidityMonths())
            .maxParticipants(dto.getMaxParticipants())
            .minParticipants(dto.getMinParticipants())
            .competencyLinks(dto.getCompetencyLinks())
            .prerequisites(dto.getPrerequisites())
            .metadata(dto.getMetadata())
            .isActive(true)
            .build();
        
        training = trainingRepository.save(training);
        log.info("Created training {}", training.getTitle());
        return mapTrainingToDTO(training);
    }

    // ========================================
    // TRAINING SESSION MANAGEMENT
    // ========================================
    
    @Transactional(readOnly = true)
    public List<TrainingSessionDTO> getUpcomingSessions(LocalDate startDate, LocalDate endDate) {
        return sessionRepository.findUpcomingSessions(startDate, endDate).stream()
            .map(this::mapSessionToDTO)
            .collect(Collectors.toList());
    }
    
    public TrainingSessionDTO createSession(TrainingSessionCreateDTO dto) {
        Training training = trainingRepository.findById(dto.getTrainingId())
            .orElseThrow(() -> new ResourceNotFoundException("Training", "id", dto.getTrainingId()));
        
        TrainingSession session = TrainingSession.builder()
            .training(training)
            .sessionCode(dto.getSessionCode())
            .startDate(dto.getStartDate())
            .endDate(dto.getEndDate())
            .startTime(dto.getStartTime())
            .endTime(dto.getEndTime())
            .location(dto.getLocation())
            .virtualLink(dto.getVirtualLink())
            .instructorName(dto.getInstructorName())
            .maxParticipants(dto.getMaxParticipants() != null ? dto.getMaxParticipants() : training.getMaxParticipants())
            .registrationDeadline(dto.getRegistrationDeadline())
            .status(SessionStatus.PLANNED)
            .currentParticipants(0)
            .build();
        
        session = sessionRepository.save(session);
        log.info("Created training session {} for training {}", session.getSessionCode(), training.getTitle());
        return mapSessionToDTO(session);
    }
    
    public TrainingSessionDTO openSessionRegistration(UUID sessionId) {
        TrainingSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("TrainingSession", "id", sessionId));
        
        session.setStatus(SessionStatus.OPEN_REGISTRATION);
        session = sessionRepository.save(session);
        log.info("Opened registration for session {}", session.getSessionCode());
        return mapSessionToDTO(session);
    }

    // ========================================
    // REGISTRATION MANAGEMENT
    // ========================================
    
    public TrainingRegistrationDTO registerForTraining(RegistrationRequestDTO dto) {
        TrainingSession session = sessionRepository.findById(dto.getSessionId())
            .orElseThrow(() -> new ResourceNotFoundException("TrainingSession", "id", dto.getSessionId()));
        
        // Check if already registered
        registrationRepository.findBySessionIdAndEmployeeId(dto.getSessionId(), dto.getEmployeeId())
            .ifPresent(r -> {
                throw new BusinessRuleException("Employee is already registered for this session");
            });
        
        // Check capacity
        if (session.getCurrentParticipants() >= session.getMaxParticipants()) {
            throw new BusinessRuleException("Session is full");
        }
        
        // Check registration deadline
        if (session.getRegistrationDeadline() != null && 
            LocalDate.now().isAfter(session.getRegistrationDeadline())) {
            throw new BusinessRuleException("Registration deadline has passed");
        }
        
        TrainingRegistration registration = TrainingRegistration.builder()
            .session(session)
            .employeeId(dto.getEmployeeId())
            .actionId(dto.getActionId())
            .status(RegistrationStatus.PENDING)
            .registeredAt(LocalDateTime.now())
            .attended(false)
            .certificationObtained(false)
            .build();
        
        registration = registrationRepository.save(registration);
        
        // Update session participant count
        session.setCurrentParticipants(session.getCurrentParticipants() + 1);
        sessionRepository.save(session);
        
        log.info("Employee {} registered for session {}", dto.getEmployeeId(), session.getSessionCode());
        return mapRegistrationToDTO(registration);
    }
    
    public TrainingRegistrationDTO approveRegistration(UUID registrationId, UUID approverId) {
        TrainingRegistration registration = registrationRepository.findById(registrationId)
            .orElseThrow(() -> new ResourceNotFoundException("TrainingRegistration", "id", registrationId));
        
        registration.setStatus(RegistrationStatus.APPROVED);
        registration.setApprovedBy(approverId);
        registration.setApprovedAt(LocalDateTime.now());
        registration = registrationRepository.save(registration);
        
        log.info("Registration {} approved by {}", registrationId, approverId);
        return mapRegistrationToDTO(registration);
    }
    
    public TrainingRegistrationDTO recordAttendance(UUID registrationId, boolean attended, Integer completionScore) {
        TrainingRegistration registration = registrationRepository.findById(registrationId)
            .orElseThrow(() -> new ResourceNotFoundException("TrainingRegistration", "id", registrationId));
        
        registration.setAttended(attended);
        registration.setCompletionScore(completionScore);
        registration.setStatus(attended ? RegistrationStatus.ATTENDED : RegistrationStatus.NO_SHOW);
        registration = registrationRepository.save(registration);
        
        log.info("Recorded attendance for registration {}: attended={}", registrationId, attended);
        return mapRegistrationToDTO(registration);
    }
    
    public TrainingRegistrationDTO submitFeedback(UUID registrationId, RegistrationFeedbackDTO dto) {
        TrainingRegistration registration = registrationRepository.findById(registrationId)
            .orElseThrow(() -> new ResourceNotFoundException("TrainingRegistration", "id", registrationId));
        
        registration.setFeedbackRating(dto.getRating());
        registration.setFeedbackComment(dto.getComment());
        registration.setStatus(RegistrationStatus.COMPLETED);
        registration = registrationRepository.save(registration);
        
        log.info("Feedback submitted for registration {}", registrationId);
        return mapRegistrationToDTO(registration);
    }

    // ========================================
    // DASHBOARD
    // ========================================
    
    @Transactional(readOnly = true)
    public PdiDashboardDTO getEmployeeDashboard(UUID employeeId, Integer year) {
        DevelopmentPlan plan = planRepository.findByEmployeeIdAndYear(employeeId, year).orElse(null);
        
        List<DevelopmentAction> overdueActions = actionRepository.findOverdueActions(employeeId, LocalDate.now());
        List<DevelopmentAction> upcomingActions = actionRepository.findUpcomingActions(
            employeeId, LocalDate.now(), LocalDate.now().plusDays(30));
        List<TrainingRegistration> upcomingTrainings = registrationRepository.findUpcomingByEmployeeId(
            employeeId, LocalDate.now());
        
        return PdiDashboardDTO.builder()
            .employeeId(employeeId)
            .year(year)
            .currentPlan(plan != null ? mapPlanToDTO(plan) : null)
            .overallProgress(plan != null ? plan.getOverallProgress() : 0)
            .actionsTotal(plan != null ? plan.getActionsTotal() : 0)
            .actionsCompleted(plan != null ? plan.getActionsCompleted() : 0)
            .actionsInProgress(plan != null ? (int) plan.getActions().stream()
                .filter(a -> a.getStatus() == ActionStatus.IN_PROGRESS).count() : 0)
            .actionsNotStarted(plan != null ? (int) plan.getActions().stream()
                .filter(a -> a.getStatus() == ActionStatus.NOT_STARTED).count() : 0)
            .budgetUsed(plan != null ? plan.getSpentBudget() : BigDecimal.ZERO)
            .budgetRemaining(plan != null && plan.getTotalBudget() != null ? 
                plan.getTotalBudget().subtract(plan.getSpentBudget()) : BigDecimal.ZERO)
            .upcomingActions(upcomingActions.stream().map(this::mapActionToDTO).collect(Collectors.toList()))
            .overdueActions(overdueActions.stream().map(this::mapActionToDTO).collect(Collectors.toList()))
            .upcomingTrainings(upcomingTrainings.stream().map(this::mapRegistrationToDTO).collect(Collectors.toList()))
            .build();
    }
    
    @Transactional(readOnly = true)
    public TeamPdiDashboardDTO getTeamDashboard(UUID managerId, Integer year) {
        List<DevelopmentPlan> teamPlans = planRepository.findByManagerIdAndYear(managerId, year);
        List<DevelopmentAction> actionsNeedingValidation = actionRepository.findActionsNeedingValidation(managerId);
        
        BigDecimal totalBudget = teamPlans.stream()
            .map(DevelopmentPlan::getTotalBudget)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalSpent = teamPlans.stream()
            .map(DevelopmentPlan::getSpentBudget)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int avgProgress = teamPlans.isEmpty() ? 0 :
            teamPlans.stream().mapToInt(DevelopmentPlan::getOverallProgress).sum() / teamPlans.size();
        
        List<EmployeePdiSummaryDTO> summaries = teamPlans.stream()
            .map(p -> EmployeePdiSummaryDTO.builder()
                .employeeId(p.getEmployeeId())
                .planStatus(p.getStatus().name())
                .progress(p.getOverallProgress())
                .actionsTotal(p.getActionsTotal())
                .actionsCompleted(p.getActionsCompleted())
                .budgetAllocated(p.getTotalBudget())
                .budgetSpent(p.getSpentBudget())
                .build())
            .collect(Collectors.toList());
        
        return TeamPdiDashboardDTO.builder()
            .managerId(managerId)
            .year(year)
            .teamMemberCount(teamPlans.size())
            .plansTotal(teamPlans.size())
            .plansValidated((int) teamPlans.stream().filter(p -> p.getStatus() == PlanStatus.VALIDATED || p.getStatus() == PlanStatus.IN_PROGRESS).count())
            .plansPendingValidation((int) teamPlans.stream().filter(p -> p.getStatus() == PlanStatus.SUBMITTED).count())
            .teamAverageProgress(avgProgress)
            .teamBudgetAllocated(totalBudget)
            .teamBudgetSpent(totalSpent)
            .employeeSummaries(summaries)
            .actionsNeedingValidation(actionsNeedingValidation.stream().map(this::mapActionToDTO).collect(Collectors.toList()))
            .build();
    }

    // ========================================
    // MAPPING HELPERS
    // ========================================
    
    private DevelopmentPlanDTO mapPlanToDTO(DevelopmentPlan plan) {
        return DevelopmentPlanDTO.builder()
            .id(plan.getId())
            .employeeId(plan.getEmployeeId())
            .title(plan.getTitle())
            .description(plan.getDescription())
            .year(plan.getYear())
            .startDate(plan.getStartDate())
            .endDate(plan.getEndDate())
            .status(plan.getStatus().name())
            .planType(plan.getPlanType().name())
            .managerId(plan.getManagerId())
            .hrPartnerId(plan.getHrPartnerId())
            .submittedAt(plan.getSubmittedAt())
            .validatedBy(plan.getValidatedBy())
            .validatedAt(plan.getValidatedAt())
            .validationComment(plan.getValidationComment())
            .totalBudget(plan.getTotalBudget())
            .spentBudget(plan.getSpentBudget())
            .budgetCurrency(plan.getBudgetCurrency())
            .overallProgress(plan.getOverallProgress())
            .actionsTotal(plan.getActionsTotal())
            .actionsCompleted(plan.getActionsCompleted())
            .interviewId(plan.getInterviewId())
            .careerPositionId(plan.getCareerPositionId())
            .actions(plan.getActions() != null ? 
                plan.getActions().stream().map(this::mapActionToDTO).collect(Collectors.toList()) : List.of())
            .objectives(plan.getObjectives() != null ?
                plan.getObjectives().stream().map(this::mapObjectiveToDTO).collect(Collectors.toList()) : List.of())
            .metadata(plan.getMetadata())
            .createdAt(plan.getCreatedAt())
            .updatedAt(plan.getUpdatedAt())
            .build();
    }
    
    private DevelopmentActionDTO mapActionToDTO(DevelopmentAction action) {
        return DevelopmentActionDTO.builder()
            .id(action.getId())
            .planId(action.getPlan().getId())
            .title(action.getTitle())
            .description(action.getDescription())
            .actionType(action.getActionType().name())
            .status(action.getStatus().name())
            .priority(action.getPriority().name())
            .plannedStartDate(action.getPlannedStartDate())
            .plannedEndDate(action.getPlannedEndDate())
            .actualStartDate(action.getActualStartDate())
            .actualEndDate(action.getActualEndDate())
            .progress(action.getProgress())
            .weight(action.getWeight())
            .estimatedCost(action.getEstimatedCost())
            .actualCost(action.getActualCost())
            .trainingId(action.getTrainingId())
            .trainingProvider(action.getTrainingProvider())
            .trainingDurationHours(action.getTrainingDurationHours())
            .competencyId(action.getCompetencyId())
            .targetLevel(action.getTargetLevel())
            .currentLevel(action.getCurrentLevel())
            .requiresValidation(action.getRequiresValidation())
            .validatedBy(action.getValidatedBy())
            .validatedAt(action.getValidatedAt())
            .evidenceUrl(action.getEvidenceUrl())
            .certificationObtained(action.getCertificationObtained())
            .certificationName(action.getCertificationName())
            .certificationDate(action.getCertificationDate())
            .progressHistoryCount(action.getProgressHistory() != null ? action.getProgressHistory().size() : 0)
            .resources(action.getResources())
            .createdAt(action.getCreatedAt())
            .updatedAt(action.getUpdatedAt())
            .build();
    }
    
    private DevelopmentObjectiveDTO mapObjectiveToDTO(DevelopmentObjective obj) {
        return DevelopmentObjectiveDTO.builder()
            .id(obj.getId())
            .planId(obj.getPlan().getId())
            .title(obj.getTitle())
            .description(obj.getDescription())
            .objectiveType(obj.getObjectiveType().name())
            .targetDate(obj.getTargetDate())
            .isAchieved(obj.getIsAchieved())
            .achievedDate(obj.getAchievedDate())
            .competencyId(obj.getCompetencyId())
            .targetCompetencyLevel(obj.getTargetCompetencyLevel())
            .careerStepId(obj.getCareerStepId())
            .sortOrder(obj.getSortOrder())
            .createdAt(obj.getCreatedAt())
            .build();
    }
    
    private TrainingDTO mapTrainingToDTO(Training training) {
        List<TrainingSession> upcomingSessions = sessionRepository.findUpcomingByTrainingId(
            training.getId(), LocalDate.now());
        
        return TrainingDTO.builder()
            .id(training.getId())
            .title(training.getTitle())
            .description(training.getDescription())
            .trainingType(training.getTrainingType().name())
            .deliveryMode(training.getDeliveryMode().name())
            .providerName(training.getProviderName())
            .providerUrl(training.getProviderUrl())
            .durationHours(training.getDurationHours())
            .durationDays(training.getDurationDays())
            .cost(training.getCost())
            .currency(training.getCurrency())
            .isCertification(training.getIsCertification())
            .certificationName(training.getCertificationName())
            .certificationValidityMonths(training.getCertificationValidityMonths())
            .isActive(training.getIsActive())
            .maxParticipants(training.getMaxParticipants())
            .minParticipants(training.getMinParticipants())
            .competencyLinks(training.getCompetencyLinks())
            .prerequisites(training.getPrerequisites())
            .upcomingSessionCount(upcomingSessions.size())
            .metadata(training.getMetadata())
            .createdAt(training.getCreatedAt())
            .updatedAt(training.getUpdatedAt())
            .build();
    }
    
    private TrainingSessionDTO mapSessionToDTO(TrainingSession session) {
        boolean isOpen = session.getStatus() == SessionStatus.OPEN_REGISTRATION &&
            session.getCurrentParticipants() < session.getMaxParticipants() &&
            (session.getRegistrationDeadline() == null || !LocalDate.now().isAfter(session.getRegistrationDeadline()));
        
        return TrainingSessionDTO.builder()
            .id(session.getId())
            .trainingId(session.getTraining().getId())
            .trainingTitle(session.getTraining().getTitle())
            .sessionCode(session.getSessionCode())
            .startDate(session.getStartDate())
            .endDate(session.getEndDate())
            .startTime(session.getStartTime())
            .endTime(session.getEndTime())
            .location(session.getLocation())
            .virtualLink(session.getVirtualLink())
            .instructorName(session.getInstructorName())
            .status(session.getStatus().name())
            .maxParticipants(session.getMaxParticipants())
            .currentParticipants(session.getCurrentParticipants())
            .availableSpots(session.getMaxParticipants() - session.getCurrentParticipants())
            .registrationDeadline(session.getRegistrationDeadline())
            .isRegistrationOpen(isOpen)
            .createdAt(session.getCreatedAt())
            .build();
    }
    
    private TrainingRegistrationDTO mapRegistrationToDTO(TrainingRegistration reg) {
        return TrainingRegistrationDTO.builder()
            .id(reg.getId())
            .sessionId(reg.getSession().getId())
            .sessionCode(reg.getSession().getSessionCode())
            .trainingId(reg.getSession().getTraining().getId())
            .trainingTitle(reg.getSession().getTraining().getTitle())
            .employeeId(reg.getEmployeeId())
            .actionId(reg.getActionId())
            .status(reg.getStatus().name())
            .registeredAt(reg.getRegisteredAt())
            .approvedBy(reg.getApprovedBy())
            .approvedAt(reg.getApprovedAt())
            .attended(reg.getAttended())
            .completionScore(reg.getCompletionScore())
            .certificationObtained(reg.getCertificationObtained())
            .feedbackRating(reg.getFeedbackRating())
            .feedbackComment(reg.getFeedbackComment())
            .cancellationReason(reg.getCancellationReason())
            .createdAt(reg.getCreatedAt())
            .build();
    }
}
