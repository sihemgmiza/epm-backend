package com.epm.workflow.service;

import com.epm.common.exception.EpmException;
import com.epm.workflow.dto.*;
import com.epm.workflow.entity.*;
import com.epm.workflow.enums.*;
import com.epm.workflow.repository.*;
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
 * Service principal de gestion des workflows
 * Epic 15 - US-WH-001 à US-WH-010
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowInstanceRepository workflowRepository;
    private final WorkflowHistoryRepository historyRepository;
    private final WorkflowConfigurationRepository configRepository;
    private final WorkflowDelegationRepository delegationRepository;
    private final WorkflowNotificationService notificationService;

    private static final int DEFAULT_DEADLINE_DAYS = 30;
    private static final int ESCALATION_DAYS = 7;

    /**
     * Créer une nouvelle instance de workflow
     * US-WH-001: Workflow organisationnel 3 niveaux
     */
    @Transactional
    public WorkflowResponse createWorkflow(CreateWorkflowRequest request, UUID initiatorId, String initiatorName) {
        log.info("Creating workflow for entity type: {}, entityId: {}", request.getEntityType(), request.getEntityId());

        // Vérifier qu'il n'y a pas déjà un workflow actif pour cette entité
        workflowRepository.findByEntityTypeAndEntityIdAndStatusNot(
            request.getEntityType(), request.getEntityId(), WorkflowStatus.CANCELLED
        ).ifPresent(existing -> {
            if (!existing.getStatus().isFinal()) {
                throw EpmException.conflict("A workflow is already in progress for this entity");
            }
        });

        // Récupérer la configuration active
        WorkflowConfiguration config = getActiveConfiguration(request.getMatrixType(), request.getConfigurationId());

        // Créer l'instance de workflow
        WorkflowInstance workflow = WorkflowInstance.builder()
            .matrixType(request.getMatrixType())
            .entityType(request.getEntityType())
            .entityId(request.getEntityId())
            .status(WorkflowStatus.DRAFT)
            .currentLevel(0)
            .maxLevels(config.getNumberOfLevels())
            .initiatedBy(initiatorId)
            .departmentId(request.getDepartmentId())
            .deadline(LocalDateTime.now().plusDays(config.getDefaultDeadlineDays()))
            .metadata(request.getMetadata())
            .configurationId(config.getId())
            .build();

        // Créer les étapes du workflow
        createWorkflowSteps(workflow, config);

        workflow = workflowRepository.save(workflow);

        // Enregistrer l'historique
        recordHistory(workflow, WorkflowAction.SUBMIT, null, WorkflowStatus.DRAFT, 
                     initiatorId, initiatorName, "Workflow created");

        log.info("Workflow created with code: {}", workflow.getWorkflowCode());
        return mapToResponse(workflow);
    }

    /**
     * Exécuter une action sur le workflow
     * US-WH-001: Transitions d'état du workflow
     */
    @Transactional
    public WorkflowResponse executeAction(UUID workflowId, WorkflowActionRequest request, 
                                          UUID actorId, String actorName, String actorRole,
                                          String ipAddress, String userAgent) {
        WorkflowInstance workflow = getWorkflowOrThrow(workflowId);
        
        // Vérifier si l'acteur est le valideur actuel ou un délégué
        UUID effectiveActorId = actorId;
        boolean isDelegated = false;
        UUID delegatorId = null;

        if (!actorId.equals(workflow.getCurrentValidatorId())) {
            // Vérifier la délégation
            Optional<WorkflowDelegation> delegation = delegationRepository.findActiveDelegation(
                workflow.getCurrentValidatorId(), workflow.getMatrixType(), LocalDateTime.now());
            
            if (delegation.isPresent() && delegation.get().getDelegateId().equals(actorId)) {
                isDelegated = true;
                delegatorId = workflow.getCurrentValidatorId();
            } else {
                throw EpmException.forbidden("You are not authorized to perform this action on this workflow");
            }
        }

        WorkflowStatus previousStatus = workflow.getStatus();
        WorkflowStatus newStatus = executeTransition(workflow, request.getAction());

        workflow.setStatus(newStatus);
        updateWorkflowAfterAction(workflow, request.getAction(), newStatus);
        
        workflow = workflowRepository.save(workflow);

        // Enregistrer l'historique avec les détails de délégation
        WorkflowHistory history = WorkflowHistory.builder()
            .workflowInstance(workflow)
            .action(request.getAction())
            .previousStatus(previousStatus)
            .newStatus(newStatus)
            .actorId(actorId)
            .actorName(actorName)
            .actorRole(actorRole)
            .actionDate(LocalDateTime.now())
            .comment(request.getComment())
            .validationLevel(workflow.getCurrentLevel())
            .ipAddress(ipAddress)
            .userAgent(userAgent)
            .delegatedAction(isDelegated)
            .delegatedFrom(delegatorId)
            .sessionId(UUID.randomUUID())
            .build();
        
        historyRepository.save(history);

        // Envoyer les notifications
        notificationService.sendTransitionNotification(workflow, request.getAction(), actorName);

        log.info("Workflow {} transitioned from {} to {} by action {}", 
                workflow.getWorkflowCode(), previousStatus, newStatus, request.getAction());
        
        return mapToResponse(workflow);
    }

    /**
     * Exécuter la transition d'état selon l'action
     */
    private WorkflowStatus executeTransition(WorkflowInstance workflow, WorkflowAction action) {
        WorkflowStatus currentStatus = workflow.getStatus();

        return switch (action) {
            case SUBMIT -> {
                if (currentStatus != WorkflowStatus.DRAFT && currentStatus != WorkflowStatus.RETURNED) {
                    throw EpmException.badRequest("Cannot submit workflow in status: " + currentStatus);
                }
                yield WorkflowStatus.PENDING_N1;
            }
            case VALIDATE -> {
                if (!currentStatus.isPending()) {
                    throw EpmException.badRequest("Cannot validate workflow in status: " + currentStatus);
                }
                Integer nextLevel = workflow.getCurrentLevel() + 1;
                if (nextLevel >= workflow.getMaxLevels()) {
                    yield WorkflowStatus.VALIDATED;
                }
                yield getStatusForLevel(nextLevel);
            }
            case RETURN -> {
                if (!currentStatus.isPending()) {
                    throw EpmException.badRequest("Cannot return workflow in status: " + currentStatus);
                }
                // RG-WH-02: Le retour à une étape antérieure annule les validations suivantes
                yield WorkflowStatus.RETURNED;
            }
            case REJECT -> {
                if (!currentStatus.isPending()) {
                    throw EpmException.badRequest("Cannot reject workflow in status: " + currentStatus);
                }
                yield WorkflowStatus.REJECTED;
            }
            case CANCEL -> WorkflowStatus.CANCELLED;
            case ESCALATE -> {
                if (!currentStatus.isPending()) {
                    throw EpmException.badRequest("Cannot escalate workflow in status: " + currentStatus);
                }
                workflow.setEscalated(true);
                yield currentStatus; // L'escalade ne change pas le statut
            }
            case COMMENT -> currentStatus; // Le commentaire ne change pas le statut
        };
    }

    private void updateWorkflowAfterAction(WorkflowInstance workflow, WorkflowAction action, WorkflowStatus newStatus) {
        if (action == WorkflowAction.VALIDATE && newStatus.isPending()) {
            workflow.setCurrentLevel(workflow.getCurrentLevel() + 1);
            updateCurrentValidator(workflow);
        } else if (action == WorkflowAction.RETURN) {
            workflow.setCurrentLevel(0);
            resetValidationSteps(workflow);
        } else if (newStatus.isFinal()) {
            workflow.setCompletedAt(LocalDateTime.now());
        }

        // Mettre à jour l'étape actuelle
        updateCurrentStep(workflow, action, newStatus);
    }

    private void updateCurrentStep(WorkflowInstance workflow, WorkflowAction action, WorkflowStatus newStatus) {
        workflow.getSteps().stream()
            .filter(s -> s.getLevel().equals(workflow.getCurrentLevel()))
            .findFirst()
            .ifPresent(step -> {
                if (action == WorkflowAction.VALIDATE) {
                    step.setStatus(WorkflowStatus.VALIDATED);
                    step.setCompletedAt(LocalDateTime.now());
                } else if (action == WorkflowAction.RETURN || action == WorkflowAction.REJECT) {
                    step.setStatus(newStatus);
                    step.setCompletedAt(LocalDateTime.now());
                }
            });

        // Activer l'étape suivante si nécessaire
        if (newStatus.isPending()) {
            workflow.getSteps().stream()
                .filter(s -> s.getLevel().equals(workflow.getCurrentLevel()))
                .findFirst()
                .ifPresent(step -> {
                    step.setStatus(newStatus);
                    step.setStartedAt(LocalDateTime.now());
                });
        }
    }

    private void resetValidationSteps(WorkflowInstance workflow) {
        workflow.getSteps().forEach(step -> {
            if (step.getLevel() > 0) {
                step.setStatus(WorkflowStatus.DRAFT);
                step.setStartedAt(null);
                step.setCompletedAt(null);
                step.setComment(null);
            }
        });
    }

    private void updateCurrentValidator(WorkflowInstance workflow) {
        // TODO: Implémenter la logique pour déterminer le valideur suivant
        // basée sur le rôle défini dans la configuration
    }

    private WorkflowStatus getStatusForLevel(int level) {
        return switch (level) {
            case 1 -> WorkflowStatus.PENDING_N1;
            case 2 -> WorkflowStatus.PENDING_N2;
            case 3 -> WorkflowStatus.PENDING_N3;
            default -> throw EpmException.badRequest("Invalid validation level: " + level);
        };
    }

    /**
     * Récupérer un workflow par ID
     */
    @Transactional(readOnly = true)
    public WorkflowResponse getWorkflow(UUID workflowId) {
        return mapToResponse(getWorkflowOrThrow(workflowId));
    }

    /**
     * Récupérer l'historique d'un workflow
     * US-WH-004: Historisation des validations
     */
    @Transactional(readOnly = true)
    public List<WorkflowHistoryResponse> getWorkflowHistory(UUID workflowId) {
        List<WorkflowHistory> history = historyRepository.findByWorkflowInstanceIdOrderByActionDateDesc(workflowId);
        return history.stream()
            .map(this::mapHistoryToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Récupérer les workflows en attente pour un valideur
     */
    @Transactional(readOnly = true)
    public Page<WorkflowResponse> getPendingWorkflowsForValidator(UUID validatorId, Pageable pageable) {
        List<WorkflowStatus> pendingStatuses = List.of(
            WorkflowStatus.PENDING_N1, WorkflowStatus.PENDING_N2, WorkflowStatus.PENDING_N3
        );
        
        // Inclure les workflows délégués
        List<WorkflowDelegation> delegations = delegationRepository.findActiveDelegationsForDelegate(
            validatorId, LocalDateTime.now());
        
        Page<WorkflowInstance> workflows = workflowRepository.findPendingForValidator(validatorId, pendingStatuses, pageable);
        return workflows.map(this::mapToResponse);
    }

    /**
     * Récupérer le dashboard des workflows
     * US-WH-008: Dashboard suivi workflows
     */
    @Transactional(readOnly = true)
    public WorkflowDashboardResponse getDashboard(UUID departmentId) {
        List<WorkflowStatus> pendingStatuses = List.of(
            WorkflowStatus.PENDING_N1, WorkflowStatus.PENDING_N2, WorkflowStatus.PENDING_N3
        );

        long totalPending = workflowRepository.countByStatus(WorkflowStatus.PENDING_N1) +
                           workflowRepository.countByStatus(WorkflowStatus.PENDING_N2) +
                           workflowRepository.countByStatus(WorkflowStatus.PENDING_N3);
        
        List<WorkflowInstance> overdueWorkflows = workflowRepository.findOverdueWorkflows(
            LocalDateTime.now(), pendingStatuses);

        return WorkflowDashboardResponse.builder()
            .totalPending(totalPending)
            .totalValidated(workflowRepository.countByStatus(WorkflowStatus.VALIDATED))
            .totalReturned(workflowRepository.countByStatus(WorkflowStatus.RETURNED))
            .totalRejected(workflowRepository.countByStatus(WorkflowStatus.REJECTED))
            .overdueCount(overdueWorkflows.size())
            .averageCompletionDays(workflowRepository.getAverageCompletionTimeInDays())
            .overdueWorkflows(overdueWorkflows.stream().map(this::mapToResponse).collect(Collectors.toList()))
            .build();
    }

    /**
     * Récupérer les workflows initiés par un utilisateur
     */
    @Transactional(readOnly = true)
    public Page<WorkflowResponse> getWorkflowsByInitiator(UUID initiatorId, Pageable pageable) {
        Page<WorkflowInstance> workflows = workflowRepository.findByInitiator(initiatorId, pageable);
        return workflows.map(this::mapToResponse);
    }

    /**
     * Exporter l'historique des workflows
     * US-WH-009: Export vers Excel/PDF/CSV
     */
    public byte[] exportHistory(UUID departmentId, String startDate, String endDate, String format) {
        // TODO: Implement actual export logic
        log.info("Exporting workflow history - department: {}, startDate: {}, endDate: {}, format: {}",
                departmentId, startDate, endDate, format);
        return new byte[0]; // Placeholder
    }

    // ==================== Helper Methods ====================

    private WorkflowInstance getWorkflowOrThrow(UUID workflowId) {
        return workflowRepository.findById(workflowId)
            .orElseThrow(() -> EpmException.notFound("Workflow", workflowId));
    }

    private WorkflowConfiguration getActiveConfiguration(MatrixType matrixType, UUID configId) {
        if (configId != null) {
            return configRepository.findById(configId)
                .orElseThrow(() -> EpmException.notFound("WorkflowConfiguration", configId));
        }
        return configRepository.findActiveConfigForMatrixType(matrixType, LocalDateTime.now())
            .orElseThrow(() -> EpmException.notFound("WorkflowConfiguration", 
                "No active configuration found for matrix type: " + matrixType));
    }

    private void createWorkflowSteps(WorkflowInstance workflow, WorkflowConfiguration config) {
        for (WorkflowConfiguration.StepDefinition stepDef : config.getStepDefinitions()) {
            WorkflowStep step = WorkflowStep.builder()
                .level(stepDef.getLevel())
                .stepName(stepDef.getStepName())
                .validatorRole(stepDef.getValidatorRole())
                .status(WorkflowStatus.DRAFT)
                .optional(stepDef.isOptional())
                .skipCondition(stepDef.getSkipCondition())
                .deadlineDays(stepDef.getDeadlineDays())
                .build();
            workflow.addStep(step);
        }
    }

    private void recordHistory(WorkflowInstance workflow, WorkflowAction action, 
                              WorkflowStatus previousStatus, WorkflowStatus newStatus,
                              UUID actorId, String actorName, String comment) {
        WorkflowHistory history = WorkflowHistory.builder()
            .workflowInstance(workflow)
            .action(action)
            .previousStatus(previousStatus)
            .newStatus(newStatus)
            .actorId(actorId)
            .actorName(actorName)
            .actionDate(LocalDateTime.now())
            .comment(comment)
            .sessionId(UUID.randomUUID())
            .build();
        historyRepository.save(history);
    }

    private WorkflowResponse mapToResponse(WorkflowInstance workflow) {
        return WorkflowResponse.builder()
            .id(workflow.getId())
            .workflowCode(workflow.getWorkflowCode())
            .matrixType(workflow.getMatrixType())
            .entityType(workflow.getEntityType())
            .entityId(workflow.getEntityId())
            .status(workflow.getStatus())
            .currentLevel(workflow.getCurrentLevel())
            .maxLevels(workflow.getMaxLevels())
            .initiatedBy(workflow.getInitiatedBy())
            .initiatedAt(workflow.getInitiatedAt())
            .currentValidatorId(workflow.getCurrentValidatorId())
            .departmentId(workflow.getDepartmentId())
            .deadline(workflow.getDeadline())
            .overdue(workflow.isOverdue())
            .escalated(workflow.isEscalated())
            .completedAt(workflow.getCompletedAt())
            .steps(workflow.getSteps().stream().map(this::mapStepToResponse).collect(Collectors.toList()))
            .metadata(workflow.getMetadata())
            .build();
    }

    private WorkflowStepResponse mapStepToResponse(WorkflowStep step) {
        return WorkflowStepResponse.builder()
            .id(step.getId())
            .level(step.getLevel())
            .stepName(step.getStepName())
            .validatorRole(step.getValidatorRole())
            .validatorId(step.getValidatorId())
            .validatorName(step.getValidatorName())
            .status(step.getStatus())
            .optional(step.isOptional())
            .startedAt(step.getStartedAt())
            .completedAt(step.getCompletedAt())
            .comment(step.getComment())
            .overdue(step.isOverdue())
            .build();
    }

    private WorkflowHistoryResponse mapHistoryToResponse(WorkflowHistory history) {
        return WorkflowHistoryResponse.builder()
            .id(history.getId())
            .action(history.getAction())
            .previousStatus(history.getPreviousStatus())
            .newStatus(history.getNewStatus())
            .actorId(history.getActorId())
            .actorName(history.getActorName())
            .actorRole(history.getActorRole())
            .actionDate(history.getActionDate())
            .comment(history.getComment())
            .validationLevel(history.getValidationLevel())
            .delegatedAction(history.isDelegatedAction())
            .changedFields(history.getChangedFields())
            .build();
    }
}
