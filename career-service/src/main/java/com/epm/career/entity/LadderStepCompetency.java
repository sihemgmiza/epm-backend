package com.epm.career.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Competency;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ladder_step_competency", indexes = {
    @Index(name = "idx_lsc_step", columnList = "step_id"),
    @Index(name = "idx_lsc_competency", columnList = "competency_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LadderStepCompetency extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "step_id", nullable = false)
    private CareerLadderStep step;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id", nullable = false)
    private Competency competency;

    @Column(name = "required_level", nullable = false)
    private Integer requiredLevel;

    @Column(name = "is_mandatory")
    @Builder.Default
    private Boolean isMandatory = true;

    @Column(name = "weight", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal weight = BigDecimal.ONE;
}
