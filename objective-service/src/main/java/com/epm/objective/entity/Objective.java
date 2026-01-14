package com.epm.objective.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "objectives", schema = "objectives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Objective extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_id", nullable = false)
    private ObjectiveCycle cycle;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ObjectiveType type = ObjectiveType.INDIVIDUAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ObjectiveCategory category = ObjectiveCategory.PERFORMANCE;

    @Column(name = "is_specific")
    @Builder.Default
    private Boolean isSpecific = false;

    @Column(name = "specific_details", length = 1000)
    private String specificDetails;

    @Column(name = "is_measurable")
    @Builder.Default
    private Boolean isMeasurable = false;

    @Column(name = "measure_type")
    @Enumerated(EnumType.STRING)
    private MeasureType measureType;

    @Column(name = "target_value", precision = 15, scale = 2)
    private BigDecimal targetValue;

    @Column(name = "target_unit")
    private String targetUnit;

    @Column(name = "baseline_value", precision = 15, scale = 2)
    private BigDecimal baselineValue;

    @Column(name = "is_achievable")
    @Builder.Default
    private Boolean isAchievable = false;

    @Column(name = "achievable_justification", length = 1000)
    private String achievableJustification;

    @Column(name = "is_relevant")
    @Builder.Default
    private Boolean isRelevant = false;

    @Column(name = "relevant_alignment", length = 1000)
    private String relevantAlignment;

    @Column(name = "is_time_bound")
    @Builder.Default
    private Boolean isTimeBound = false;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "smart_score")
    private Integer smartScore;

    @Column(nullable = false)
    @Builder.Default
    private Integer weight = 20;

    @Column(name = "current_value", precision = 15, scale = 2)
    private BigDecimal currentValue;

    @Column(name = "progress_percentage")
    @Builder.Default
    private Integer progressPercentage = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ObjectiveStatus status = ObjectiveStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_objective_id")
    private Objective parentObjective;

    @OneToMany(mappedBy = "parentObjective", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Objective> childObjectives = new ArrayList<>();

    @Column(name = "cascade_weight")
    private Integer cascadeWeight;

    @Column(name = "cascade_level")
    @Builder.Default
    private Integer cascadeLevel = 0;

    @Column(name = "manager_id")
    private UUID managerId;

    @Column(name = "validated_by")
    private UUID validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "validation_comment", length = 1000)
    private String validationComment;

    @Column(name = "rejected_reason", length = 1000)
    private String rejectedReason;

    @OneToMany(mappedBy = "objective", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<KeyResult> keyResults = new ArrayList<>();

    @OneToMany(mappedBy = "objective", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ObjectiveProgress> progressHistory = new ArrayList<>();

    @OneToMany(mappedBy = "objective", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ObjectiveCompetencyLink> linkedCompetencies = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @PrePersist
    @PreUpdate
    public void calculateSmartScore() {
        int score = 0;
        if (Boolean.TRUE.equals(isSpecific)) score++;
        if (Boolean.TRUE.equals(isMeasurable)) score++;
        if (Boolean.TRUE.equals(isAchievable)) score++;
        if (Boolean.TRUE.equals(isRelevant)) score++;
        if (Boolean.TRUE.equals(isTimeBound)) score++;
        this.smartScore = score;
    }
}
