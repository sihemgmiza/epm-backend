package com.epm.workflow.service;

import com.epm.common.exception.EpmException;
import com.epm.workflow.dto.*;
import com.epm.workflow.entity.WorkflowDelegation;
import com.epm.workflow.repository.WorkflowDelegationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service de gestion des délégations de validation
 * Epic 15 - US-WH-006: Délégation de validation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowDelegationService {

    private final WorkflowDelegationRepository delegationRepository;

    /**
     * Créer une nouvelle délégation
     * US-WH-006: Délégation de validation
     */
    @Transactional
    public DelegationResponse createDelegation(CreateDelegationRequest request, UUID delegatorId, String delegatorName) {
        log.info("Creating delegation from {} to {}", delegatorId, request.getDelegateId());

        // Valider les dates
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw EpmException.badRequest("Start date must be before end date");
        }

        if (request.getEndDate().isBefore(LocalDateTime.now())) {
            throw EpmException.badRequest("End date must be in the future");
        }

        // Vérifier qu'il n'y a pas déjà une délégation active pour ce type
        List<WorkflowDelegation> existingDelegations = delegationRepository.findActiveDelegationsByDelegator(
            delegatorId, LocalDateTime.now());
        
        boolean hasConflict = existingDelegations.stream()
            .anyMatch(d -> d.getMatrixType() == null || d.getMatrixType() == request.getMatrixType());
        
        if (hasConflict) {
            throw EpmException.conflict("An active delegation already exists for this matrix type");
        }

        WorkflowDelegation delegation = WorkflowDelegation.builder()
            .delegatorId(delegatorId)
            .delegatorName(delegatorName)
            .delegateId(request.getDelegateId())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .scope(request.getMatrixType() == null ? 
                   WorkflowDelegation.DelegationScope.ALL : 
                   WorkflowDelegation.DelegationScope.MATRIX_TYPE)
            .matrixType(request.getMatrixType())
            .departmentId(request.getDepartmentId())
            .reason(request.getReason())
            .active(true)
            .build();

        delegation = delegationRepository.save(delegation);

        log.info("Delegation created with ID: {}", delegation.getId());
        
        // TODO: Send notification to delegate
        
        return mapToResponse(delegation);
    }

    /**
     * Révoquer une délégation
     */
    @Transactional
    public void revokeDelegation(UUID delegationId, UUID revokedBy, String reason) {
        WorkflowDelegation delegation = delegationRepository.findById(delegationId)
            .orElseThrow(() -> EpmException.notFound("Delegation", delegationId));

        if (!delegation.getDelegatorId().equals(revokedBy)) {
            throw EpmException.forbidden("Only the delegator can revoke a delegation");
        }

        if (!delegation.isActive()) {
            throw EpmException.badRequest("Delegation is already inactive");
        }

        delegation.revoke(revokedBy, reason);
        delegationRepository.save(delegation);

        log.info("Delegation {} revoked by {}", delegationId, revokedBy);
        
        // TODO: Send notification to delegate about revocation
    }

    /**
     * Récupérer les délégations créées par un utilisateur
     */
    @Transactional(readOnly = true)
    public List<DelegationResponse> getDelegationsByDelegator(UUID delegatorId) {
        return delegationRepository.findByDelegatorIdOrderByCreatedAtDesc(delegatorId)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Récupérer les délégations reçues par un utilisateur
     */
    @Transactional(readOnly = true)
    public List<DelegationResponse> getDelegationsForDelegate(UUID delegateId) {
        return delegationRepository.findByDelegateIdOrderByCreatedAtDesc(delegateId)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Vérifier si un utilisateur peut agir au nom d'un autre
     */
    @Transactional(readOnly = true)
    public boolean canActOnBehalfOf(UUID delegateId, UUID delegatorId) {
        List<WorkflowDelegation> delegations = delegationRepository.findActiveDelegationsForDelegate(
            delegateId, LocalDateTime.now());
        
        return delegations.stream()
            .anyMatch(d -> d.getDelegatorId().equals(delegatorId));
    }

    /**
     * Désactiver automatiquement les délégations expirées
     * RG-WH-04: Une délégation expire automatiquement à la date de fin
     */
    @Scheduled(cron = "0 0 1 * * *") // Chaque jour à 1h du matin
    @Transactional
    public void deactivateExpiredDelegations() {
        log.info("Processing expired delegations");
        
        List<WorkflowDelegation> expired = delegationRepository.findExpiredDelegations(LocalDateTime.now());
        
        for (WorkflowDelegation delegation : expired) {
            delegation.setActive(false);
            delegationRepository.save(delegation);
            log.info("Deactivated expired delegation: {}", delegation.getId());
        }
        
        log.info("Processed {} expired delegations", expired.size());
    }

    private DelegationResponse mapToResponse(WorkflowDelegation delegation) {
        return DelegationResponse.builder()
            .id(delegation.getId())
            .delegatorId(delegation.getDelegatorId())
            .delegatorName(delegation.getDelegatorName())
            .delegateId(delegation.getDelegateId())
            .delegateName(delegation.getDelegateName())
            .startDate(delegation.getStartDate())
            .endDate(delegation.getEndDate())
            .scope(delegation.getScope().name())
            .matrixType(delegation.getMatrixType())
            .departmentId(delegation.getDepartmentId())
            .reason(delegation.getReason())
            .active(delegation.isActive())
            .currentlyActive(delegation.isCurrentlyActive())
            .build();
    }
}
