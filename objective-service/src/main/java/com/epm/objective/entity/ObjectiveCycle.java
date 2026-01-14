package com.epm.objective.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "objective_cycles", schema = "objectives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveCycle extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "year_value", nullable = false)
    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CyclePeriod period;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "definition_start_date")
    private LocalDate definitionStartDate;

    @Column(name = "definition_end_date")
    private LocalDate definitionEndDate;

    @Column(name = "midterm_review_date")
    private LocalDate midtermReviewDate;

    @Column(name = "final_review_date")
    private LocalDate finalReviewDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CycleStatus status = CycleStatus.DRAFT;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "min_objectives")
    @Builder.Default
    private Integer minObjectives = 3;

    @Column(name = "max_objectives")
    @Builder.Default
    private Integer maxObjectives = 7;

    @Column(name = "weight_total_required")
    @Builder.Default
    private Integer weightTotalRequired = 100;

    @Column(name = "allow_cascade")
    @Builder.Default
    private Boolean allowCascade = true;

    @Column(name = "require_smart_validation")
    @Builder.Default
    private Boolean requireSmartValidation = true;

    @OneToMany(mappedBy = "cycle", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Objective> objectives = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> settings;
}
