package com.epm.objective.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "key_results", schema = "objectives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeyResult extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "objective_id", nullable = false)
    private Objective objective;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "measure_type", nullable = false)
    @Builder.Default
    private MeasureType measureType = MeasureType.NUMERIC;

    @Column(name = "target_value", precision = 15, scale = 2, nullable = false)
    private BigDecimal targetValue;

    @Column(name = "target_unit")
    private String targetUnit;

    @Column(name = "baseline_value", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal baselineValue = BigDecimal.ZERO;

    @Column(name = "current_value", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal currentValue = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Integer weight = 100;

    @Column(name = "progress_percentage")
    @Builder.Default
    private Integer progressPercentage = 0;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private KeyResultStatus status = KeyResultStatus.NOT_STARTED;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @OneToMany(mappedBy = "keyResult", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<KeyResultUpdate> updates = new ArrayList<>();

    public void calculateProgress() {
        if (targetValue == null || targetValue.compareTo(BigDecimal.ZERO) == 0) {
            this.progressPercentage = 0;
            return;
        }
        BigDecimal range = targetValue.subtract(baselineValue != null ? baselineValue : BigDecimal.ZERO);
        if (range.compareTo(BigDecimal.ZERO) == 0) {
            this.progressPercentage = currentValue.compareTo(targetValue) >= 0 ? 100 : 0;
            return;
        }
        BigDecimal progress = currentValue.subtract(baselineValue != null ? baselineValue : BigDecimal.ZERO);
        this.progressPercentage = Math.min(100, Math.max(0,
            progress.multiply(BigDecimal.valueOf(100)).divide(range, 0, RoundingMode.HALF_UP).intValue()));
    }
}
