package com.epm.pdi.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "development_objectives")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DevelopmentObjective extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private DevelopmentPlan plan;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "objective_type", nullable = false)
    private DevelopmentObjectiveType objectiveType;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "is_achieved")
    @Builder.Default
    private Boolean isAchieved = false;

    @Column(name = "achieved_date")
    private LocalDate achievedDate;

    // Links
    @Column(name = "competency_id")
    private UUID competencyId;

    @Column(name = "target_competency_level")
    private Integer targetCompetencyLevel;

    @Column(name = "career_step_id")
    private UUID careerStepId;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;
}
