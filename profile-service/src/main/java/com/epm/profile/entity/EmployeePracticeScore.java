package com.epm.profile.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "employee_practice_score")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeePracticeScore extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "competency_id", nullable = false)
    private UUID competencyId;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "total_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalHours;

    @Column(name = "practice_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal practiceScore;

    @Column(name = "frequency_score", precision = 5, scale = 2)
    private BigDecimal frequencyScore;

    @Column(name = "recency_score", precision = 5, scale = 2)
    private BigDecimal recencyScore;

    @Column(name = "consistency_score", precision = 5, scale = 2)
    private BigDecimal consistencyScore;

    @Column(name = "correlation_declared", precision = 5, scale = 2)
    private BigDecimal correlationDeclared;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "source_timesheets", columnDefinition = "jsonb")
    private List<Long> sourceTimesheets;

    @Column(name = "calculation_date", nullable = false)
    private LocalDateTime calculationDate;
}
