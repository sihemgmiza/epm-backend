package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Competency;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee_skill_metric", indexes = {
    @Index(name = "idx_esm_employee", columnList = "employee_id"),
    @Index(name = "idx_esm_competency", columnList = "competency_id"),
    @Index(name = "idx_esm_practiced", columnList = "is_practiced")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmployeeSkillMetric extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id", nullable = false)
    private Competency competency;

    @Column(name = "period_year")
    private Integer periodYear;

    @Column(name = "period_month")
    private Integer periodMonth;

    @Column(name = "total_hours_12m", precision = 10, scale = 2)
    private BigDecimal totalHours12m;

    @Column(name = "total_hours_6m", precision = 10, scale = 2)
    private BigDecimal totalHours6m;

    @Column(name = "total_hours_3m", precision = 10, scale = 2)
    private BigDecimal totalHours3m;

    @Column(name = "is_practiced")
    private Boolean isPracticed;

    @Column(name = "practice_score")
    private Integer practiceScore;

    @Column(name = "trend")
    private String trend;

    @Column(name = "last_practice_date")
    private LocalDate lastPracticeDate;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;
}
