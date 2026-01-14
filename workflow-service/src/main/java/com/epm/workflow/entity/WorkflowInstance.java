package com.epm.workflow.entity;

import com.epm.workflow.enums.MatrixType;
import com.epm.workflow.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Instance d'un workflow de validation
 * Epic 15 - US-WH-001: Workflow organisationnel 3 niveaux
 */
@Entity
@Table(name = "workflow_instance",
    indexes = {
        @Index(name = "idx_workflow_status", columnList = "status"),
        @Index(name = "idx_workflow_entity", columnList = "entity_type, entity_id"),
        @Index(name = "idx_workflow_initiator", columnList = "initiated_by"),
        @Index(name = "idx_workflow_current_validator", columnList = "current_validator_id")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "workflow_code", nullable = false, unique = true, length = 50)
    private String workflowCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "matrix_type", nullable = false, length = 30)
    private MatrixType matrixType;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private UUID entityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WorkflowStatus status;

    @Column(name = "current_level")
    private Integer currentLevel;

    @Column(name = "max_levels", nullable = false)
    private Integer maxLevels;

    @Column(name = "initiated_by", nullable = false)
    private UUID initiatedBy;

    @Column(name = "initiated_at", nullable = false)
    private LocalDateTime initiatedAt;

    @Column(name = "current_validator_id")
    private UUID currentValidatorId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "deadline")
    private LocalDateTime deadline;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "last_reminder_sent_at")
    private LocalDateTime lastReminderSentAt;

    @Column(name = "reminder_count")
    private Integer reminderCount = 0;

    @Column(name = "is_escalated")
    private boolean escalated = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @Column(name = "configuration_id")
    private UUID configurationId;

    @OneToMany(mappedBy = "workflowInstance", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("actionDate DESC")
    private List<WorkflowHistory> history = new ArrayList<>();

    @OneToMany(mappedBy = "workflowInstance", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("level ASC")
    private List<WorkflowStep> steps = new ArrayList<>();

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
        if (initiatedAt == null) {
            initiatedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = WorkflowStatus.DRAFT;
        }
        if (workflowCode == null) {
            workflowCode = generateWorkflowCode();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    private String generateWorkflowCode() {
        String prefix = matrixType != null ? matrixType.name().substring(0, 3) : "WKF";
        return String.format("%s-%s-%d", prefix, 
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE),
            System.nanoTime() % 10000);
    }

    public boolean isOverdue() {
        return deadline != null && LocalDateTime.now().isAfter(deadline) && !status.isFinal();
    }

    public boolean needsReminder(int reminderDaysBeforeDeadline) {
        if (deadline == null || status.isFinal()) return false;
        LocalDateTime reminderThreshold = deadline.minusDays(reminderDaysBeforeDeadline);
        return LocalDateTime.now().isAfter(reminderThreshold);
    }

    public void addHistoryEntry(WorkflowHistory entry) {
        history.add(entry);
        entry.setWorkflowInstance(this);
    }

    public void addStep(WorkflowStep step) {
        steps.add(step);
        step.setWorkflowInstance(this);
    }
}
