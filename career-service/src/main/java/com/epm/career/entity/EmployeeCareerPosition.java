package com.epm.career.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Entity
@Table(name = "employee_career_position", indexes = {
    @Index(name = "idx_ecp_employee", columnList = "employee_id"),
    @Index(name = "idx_ecp_step", columnList = "current_step_id"),
    @Index(name = "idx_ecp_ladder", columnList = "ladder_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeCareerPosition extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ladder_id", nullable = false)
    private CareerLadder ladder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_step_id", nullable = false)
    private CareerLadderStep currentStep;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "adequacy_score", precision = 5, scale = 2)
    private BigDecimal adequacyScore;

    @Column(name = "triple_score", precision = 5, scale = 2)
    private BigDecimal tripleScore;

    @Column(name = "promotion_eligible")
    @Builder.Default
    private Boolean promotionEligible = false;

    @Column(name = "gaps_count")
    @Builder.Default
    private Integer gapsCount = 0;

    @Column(name = "last_evaluation_date")
    private LocalDate lastEvaluationDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "competency_gaps", columnDefinition = "jsonb")
    private Map<String, Object> competencyGaps;
}
