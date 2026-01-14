package com.epm.pdi.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "development_actions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DevelopmentAction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private DevelopmentPlan plan;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ActionStatus status = ActionStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ActionPriority priority = ActionPriority.MEDIUM;

    // Timeline
    @Column(name = "planned_start_date")
    private LocalDate plannedStartDate;

    @Column(name = "planned_end_date")
    private LocalDate plannedEndDate;

    @Column(name = "actual_start_date")
    private LocalDate actualStartDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;

    // Progress
    @Builder.Default
    private Integer progress = 0;

    @Builder.Default
    private Integer weight = 100;

    // Budget
    @Column(name = "estimated_cost", precision = 15, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 15, scale = 2)
    private BigDecimal actualCost;

    // Training specific
    @Column(name = "training_id")
    private UUID trainingId;

    @Column(name = "training_provider")
    private String trainingProvider;

    @Column(name = "training_duration_hours")
    private Integer trainingDurationHours;

    // Competency link
    @Column(name = "competency_id")
    private UUID competencyId;

    @Column(name = "target_level")
    private Integer targetLevel;

    @Column(name = "current_level")
    private Integer currentLevel;

    // Validation
    @Column(name = "requires_validation")
    @Builder.Default
    private Boolean requiresValidation = true;

    @Column(name = "validated_by")
    private UUID validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    // Evidence
    @Column(name = "evidence_url")
    private String evidenceUrl;

    @Column(name = "certification_obtained")
    @Builder.Default
    private Boolean certificationObtained = false;

    @Column(name = "certification_name")
    private String certificationName;

    @Column(name = "certification_date")
    private LocalDate certificationDate;

    @OneToMany(mappedBy = "action", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ActionProgress> progressHistory = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> resources;
}
