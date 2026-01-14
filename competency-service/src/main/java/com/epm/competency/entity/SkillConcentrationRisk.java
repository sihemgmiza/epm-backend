package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Competency;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "skill_concentration_risk")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SkillConcentrationRisk extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id", nullable = false)
    private Competency competency;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "period_year")
    private Integer periodYear;

    @Column(name = "period_month")
    private Integer periodMonth;

    @Column(name = "hhi_index", precision = 8, scale = 6)
    private BigDecimal hhiIndex;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(name = "total_employees")
    private Integer totalEmployees;

    @Column(name = "employees_with_skill")
    private Integer employeesWithSkill;

    @Column(name = "top_holder_percent", precision = 5, scale = 2)
    private BigDecimal topHolderPercent;

    @Column(name = "top_holder_id")
    private UUID topHolderId;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;
}
