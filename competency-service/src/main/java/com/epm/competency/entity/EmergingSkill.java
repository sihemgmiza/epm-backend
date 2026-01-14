package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Competency;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "emerging_skill")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmergingSkill extends BaseEntity {

    @Column(name = "tag_name", nullable = false)
    private String tagName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id")
    private Competency competency;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "period_start")
    private LocalDate periodStart;

    @Column(name = "period_end")
    private LocalDate periodEnd;

    @Column(name = "employee_count")
    private Integer employeeCount;

    @Column(name = "total_hours", precision = 10, scale = 2)
    private BigDecimal totalHours;

    @Column(name = "previous_hours", precision = 10, scale = 2)
    private BigDecimal previousHours;

    @Column(name = "growth_rate", precision = 8, scale = 4)
    private BigDecimal growthRate;

    @Column(name = "is_mapped")
    private Boolean isMapped;

    @Column(name = "first_seen")
    private LocalDate firstSeen;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;
}
