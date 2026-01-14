package com.epm.workflow.entity;

import com.epm.workflow.enums.WorkflowAction;
import com.epm.workflow.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Historique des actions de workflow - Audit Trail
 * Epic 15 - US-WH-004: Historisation des validations
 * Epic 15 - US-WH-005: Audit trail des matrices
 */
@Entity
@Table(name = "workflow_history",
    indexes = {
        @Index(name = "idx_history_workflow", columnList = "workflow_instance_id"),
        @Index(name = "idx_history_actor", columnList = "actor_id"),
        @Index(name = "idx_history_date", columnList = "action_date"),
        @Index(name = "idx_history_session", columnList = "session_id")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_instance_id", nullable = false)
    private WorkflowInstance workflowInstance;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 20)
    private WorkflowAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 20)
    private WorkflowStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private WorkflowStatus newStatus;

    @Column(name = "actor_id", nullable = false)
    private UUID actorId;

    @Column(name = "actor_name", length = 200)
    private String actorName;

    @Column(name = "actor_role", length = 50)
    private String actorRole;

    @Column(name = "action_date", nullable = false)
    private LocalDateTime actionDate;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "validation_level")
    private Integer validationLevel;

    @Column(name = "session_id")
    private UUID sessionId;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "previous_values", columnDefinition = "jsonb")
    private Map<String, Object> previousValues;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "new_values", columnDefinition = "jsonb")
    private Map<String, Object> newValues;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "changed_fields", columnDefinition = "jsonb")
    private Map<String, Object> changedFields;

    @Column(name = "delegated_from")
    private UUID delegatedFrom;

    @Column(name = "is_delegated_action")
    private boolean delegatedAction = false;

    @PrePersist
    protected void onCreate() {
        if (actionDate == null) {
            actionDate = LocalDateTime.now();
        }
    }
}
