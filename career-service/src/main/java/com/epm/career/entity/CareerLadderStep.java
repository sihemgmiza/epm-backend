package com.epm.career.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "career_ladder_step", indexes = {
    @Index(name = "idx_step_ladder", columnList = "ladder_id"),
    @Index(name = "idx_step_order", columnList = "step_order")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CareerLadderStep extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ladder_id", nullable = false)
    private CareerLadder ladder;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Column(name = "min_duration_months")
    private Integer minDurationMonths;

    @Column(name = "salary_range_min", precision = 15, scale = 2)
    private BigDecimal salaryRangeMin;

    @Column(name = "salary_range_max", precision = 15, scale = 2)
    private BigDecimal salaryRangeMax;

    @Column(name = "is_entry_point")
    @Builder.Default
    private Boolean isEntryPoint = false;

    @Column(name = "is_terminal")
    @Builder.Default
    private Boolean isTerminal = false;

    @OneToMany(mappedBy = "step", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LadderStepCompetency> requiredCompetencies = new ArrayList<>();
}
