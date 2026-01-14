package com.epm.workflow.entity;

import com.epm.workflow.enums.MatrixType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Configuration d'un workflow par type de matrice
 * Epic 15 - US-WH-002: Configuration des étapes de validation
 * Epic 15 - US-WH-007: Workflow conditionnel
 */
@Entity
@Table(name = "workflow_configuration",
    indexes = {
        @Index(name = "idx_config_matrix_type", columnList = "matrix_type"),
        @Index(name = "idx_config_active", columnList = "is_active")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_config_matrix_version", columnNames = {"matrix_type", "config_version"})
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "matrix_type", nullable = false, length = 30)
    private MatrixType matrixType;

    @Column(name = "config_name", nullable = false, length = 100)
    private String configName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "config_version", nullable = false)
    private Integer configVersion;

    @Column(name = "number_of_levels", nullable = false)
    private Integer numberOfLevels;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "step_definitions", columnDefinition = "jsonb", nullable = false)
    private List<StepDefinition> stepDefinitions;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "conditional_rules", columnDefinition = "jsonb")
    private List<ConditionalRule> conditionalRules;

    @Column(name = "default_deadline_days", nullable = false)
    private Integer defaultDeadlineDays = 30;

    @Column(name = "reminder_days_before")
    private Integer reminderDaysBefore = 3;

    @Column(name = "escalation_days")
    private Integer escalationDays = 7;

    @Column(name = "scope", length = 50)
    private String scope; // ALL, SAME_DEPARTMENT, SPECIFIC

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "effective_from")
    private LocalDateTime effectiveFrom;

    @Column(name = "effective_to")
    private LocalDateTime effectiveTo;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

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
        if (effectiveFrom == null) {
            effectiveFrom = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Définition d'une étape de workflow
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepDefinition {
        private int level;
        private String stepName;
        private String validatorRole;
        private boolean optional;
        private String skipCondition;
        private int deadlineDays;
        private List<String> allowedActions;
    }

    /**
     * Règle conditionnelle pour le routage dynamique
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConditionalRule {
        private int priority;
        private String ruleCode;
        private String ruleName;
        private String conditionType; // DEPARTMENT, RISK_LEVEL, AMOUNT, CUSTOM
        private String operator; // EQUALS, GREATER_THAN, LESS_THAN, IN, CONTAINS
        private Object conditionValue;
        private String action; // ADD_STEP, SKIP_STEP, ROUTE_TO
        private Map<String, Object> actionParams;
        private boolean active;
    }
}
