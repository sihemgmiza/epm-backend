package com.epm.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Table dénormalisée pour le dashboard tendances (v6.6)
 * Epic 8 - US-RA-011 à US-RA-018: Dashboard Tendances d'Évaluation
 */
@Entity
@Table(name = "skill_evaluation_trend",
    indexes = {
        @Index(name = "idx_trend_employee", columnList = "employee_id"),
        @Index(name = "idx_trend_competency", columnList = "competency_id"),
        @Index(name = "idx_trend_date", columnList = "evaluation_date"),
        @Index(name = "idx_trend_category", columnList = "category"),
        @Index(name = "idx_trend_dept", columnList = "department_id")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillEvaluationTrend {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_name", length = 200)
    private String employeeName;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "department_name", length = 100)
    private String departmentName;

    @Column(name = "competency_id", nullable = false)
    private UUID competencyId;

    @Column(name = "competency_name", nullable = false, length = 200)
    private String competencyName;

    @Column(name = "category", nullable = false, length = 50)
    private String category; // SOFT, HARD, PRODUCT

    @Column(name = "evaluation_date", nullable = false)
    private LocalDate evaluationDate;

    @Column(name = "evaluation_type", length = 30)
    private String evaluationType; // SELF, MANAGER, 360

    @Column(name = "evaluator_id")
    private UUID evaluatorId;

    @Column(name = "evaluator_name", length = 200)
    private String evaluatorName;

    @Column(name = "level", nullable = false, precision = 3, scale = 2)
    private BigDecimal level;

    @Column(name = "previous_level", precision = 3, scale = 2)
    private BigDecimal previousLevel;

    @Column(name = "progression", precision = 3, scale = 2)
    private BigDecimal progression;

    @Column(name = "source_evaluation_id")
    private UUID sourceEvaluationId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (previousLevel != null && level != null) {
            progression = level.subtract(previousLevel);
        }
    }
}
