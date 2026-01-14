package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "internal_activity_mapping")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InternalActivityMapping extends BaseEntity {

    @Column(nullable = false)
    private String pattern;

    @Column(name = "activity_type", nullable = false)
    private String activityType;

    @Column(name = "impact_coefficient")
    private BigDecimal impactCoefficient;

    @Column
    private String description;

    @Column(name = "is_active")
    private Boolean isActive = true;

    // Alias method for impactCoefficient
    public BigDecimal getCoefficient() {
        return impactCoefficient;
    }
}
