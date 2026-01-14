package com.epm.workflow.entity;

import com.epm.workflow.enums.MatrixType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Délégation de pouvoir de validation
 * Epic 15 - US-WH-006: Délégation de validation
 * RG-WH-04: Une délégation de validation expire automatiquement à la date de fin définie
 */
@Entity
@Table(name = "workflow_delegation",
    indexes = {
        @Index(name = "idx_delegation_delegator", columnList = "delegator_id"),
        @Index(name = "idx_delegation_delegate", columnList = "delegate_id"),
        @Index(name = "idx_delegation_period", columnList = "start_date, end_date"),
        @Index(name = "idx_delegation_active", columnList = "is_active")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowDelegation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "delegator_id", nullable = false)
    private UUID delegatorId;

    @Column(name = "delegator_name", length = 200)
    private String delegatorName;

    @Column(name = "delegate_id", nullable = false)
    private UUID delegateId;

    @Column(name = "delegate_name", length = 200)
    private String delegateName;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope", nullable = false, length = 20)
    private DelegationScope scope;

    @Enumerated(EnumType.STRING)
    @Column(name = "matrix_type", length = 30)
    private MatrixType matrixType; // null = all types

    @Column(name = "department_id")
    private UUID departmentId; // null = all departments

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "revoked_by")
    private UUID revokedBy;

    @Column(name = "revocation_reason", columnDefinition = "TEXT")
    private String revocationReason;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isCurrentlyActive() {
        if (!active) return false;
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(startDate) && !now.isAfter(endDate);
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(endDate);
    }

    public void revoke(UUID revokedBy, String reason) {
        this.active = false;
        this.revokedAt = LocalDateTime.now();
        this.revokedBy = revokedBy;
        this.revocationReason = reason;
    }

    public enum DelegationScope {
        ALL,          // Tous les workflows
        MATRIX_TYPE,  // Un type de matrice spécifique
        SPECIFIC      // Éléments nommés spécifiques
    }
}
