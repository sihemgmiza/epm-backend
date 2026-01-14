package com.epm.talent.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "succession_candidate")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SuccessionCandidate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "succession_plan_id", nullable = false)
    private SuccessionPlan successionPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Employee candidate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReadinessLevel readiness;

    @Column(name = "readiness_score", precision = 5, scale = 2)
    private BigDecimal readinessScore;

    @Column(name = "time_to_ready_months")
    private Integer timeToReadyMonths;

    @Column(name = "priority_rank")
    private Integer priorityRank;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "development_needs", columnDefinition = "jsonb")
    private Map<String, Object> developmentNeeds;

    @Column(columnDefinition = "TEXT")
    private String comments;

    public enum ReadinessLevel {
        READY_NOW, READY_1_2_YEARS, READY_3_5_YEARS, POTENTIAL, NOT_READY
    }
}
