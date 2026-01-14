package com.epm.workflow.entity;

import com.epm.workflow.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Étape individuelle d'un workflow
 * Epic 15 - US-WH-002: Configuration des étapes de validation
 */
@Entity
@Table(name = "workflow_step",
    indexes = {
        @Index(name = "idx_step_workflow", columnList = "workflow_instance_id"),
        @Index(name = "idx_step_validator", columnList = "validator_id"),
        @Index(name = "idx_step_status", columnList = "status")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowStep {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_instance_id", nullable = false)
    private WorkflowInstance workflowInstance;

    @Column(name = "level", nullable = false)
    private Integer level;

    @Column(name = "step_name", nullable = false, length = 100)
    private String stepName;

    @Column(name = "validator_role", nullable = false, length = 50)
    private String validatorRole;

    @Column(name = "validator_id")
    private UUID validatorId;

    @Column(name = "validator_name", length = 200)
    private String validatorName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WorkflowStatus status;

    @Column(name = "is_optional")
    private boolean optional = false;

    @Column(name = "skip_condition", length = 500)
    private String skipCondition;

    @Column(name = "deadline_days")
    private Integer deadlineDays;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "delegated_to")
    private UUID delegatedTo;

    @Column(name = "delegation_id")
    private UUID delegationId;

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
        if (status == null) {
            status = WorkflowStatus.DRAFT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return status == WorkflowStatus.PENDING_N1 || 
               status == WorkflowStatus.PENDING_N2 || 
               status == WorkflowStatus.PENDING_N3;
    }

    public boolean isCompleted() {
        return status == WorkflowStatus.VALIDATED;
    }

    public boolean isOverdue() {
        if (startedAt == null || deadlineDays == null) return false;
        LocalDateTime deadline = startedAt.plusDays(deadlineDays);
        return LocalDateTime.now().isAfter(deadline) && !isCompleted();
    }
}
