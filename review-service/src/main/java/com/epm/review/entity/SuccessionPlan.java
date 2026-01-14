package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "succession_plans", schema = "review")
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class SuccessionPlan extends BaseEntity {

    @Column(name = "position_id", nullable = false)
    private UUID positionId;

    @Column(name = "position_title", nullable = false, length = 200)
    private String positionTitle;

    @Column(name = "incumbent_id")
    private UUID incumbentId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "criticality", nullable = false, length = 20)
    private PositionCriticality criticality;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", length = 20)
    private RiskLevel riskLevel;

    @Column(name = "risk_factors", columnDefinition = "TEXT")
    private String riskFactors;

    @Column(name = "expected_vacancy_date")
    private LocalDate expectedVacancyDate;

    @Column(name = "vacancy_reason", length = 100)
    private String vacancyReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PlanStatus status = PlanStatus.ACTIVE;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "last_reviewed_at")
    private LocalDateTime lastReviewedAt;

    @Column(name = "last_reviewed_by")
    private UUID lastReviewedBy;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("readiness DESC, priority ASC")
    @Builder.Default
    private List<SuccessionCandidate> candidates = new ArrayList<>();

    public enum PositionCriticality {
        CRITICAL, HIGH, MEDIUM, LOW
    }

    public enum RiskLevel {
        LOW, MODERATE, HIGH, CRITICAL
    }

    public enum PlanStatus {
        ACTIVE, UNDER_REVIEW, ON_HOLD, CLOSED
    }
}
