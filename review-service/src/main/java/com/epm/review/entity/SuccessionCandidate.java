package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "succession_candidates", schema = "review",
        uniqueConstraints = @UniqueConstraint(columnNames = {"plan_id", "candidate_id"}))
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class SuccessionCandidate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private SuccessionPlan plan;

    @Column(name = "candidate_id", nullable = false)
    private UUID candidateId;

    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "readiness", nullable = false, length = 20)
    private Readiness readiness;

    @Column(name = "readiness_score")
    private Double readinessScore;

    @Column(name = "competency_match_score")
    private Double competencyMatchScore;

    @Column(name = "experience_match_score")
    private Double experienceMatchScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "competency_gaps", columnDefinition = "jsonb")
    private List<Map<String, Object>> competencyGaps;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "development_actions", columnDefinition = "jsonb")
    private List<String> developmentActions;

    @Column(name = "strengths", columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "development_needs", columnDefinition = "TEXT")
    private String developmentNeeds;

    @Column(name = "risk_factors", columnDefinition = "TEXT")
    private String riskFactors;

    @Enumerated(EnumType.STRING)
    @Column(name = "interest_level", length = 20)
    private InterestLevel interestLevel;

    @Column(name = "mobility_constraints", columnDefinition = "TEXT")
    private String mobilityConstraints;

    @Column(name = "mentor_id")
    private UUID mentorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private CandidateStatus status = CandidateStatus.ACTIVE;

    @Column(name = "assessment_date")
    private LocalDate assessmentDate;

    @Column(name = "assessed_by")
    private UUID assessedBy;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum Readiness {
        READY_NOW, READY_1_YEAR, READY_2_YEARS, READY_3_PLUS_YEARS
    }

    public enum InterestLevel {
        HIGH, MODERATE, LOW, UNKNOWN
    }

    public enum CandidateStatus {
        ACTIVE, ON_HOLD, PROMOTED, REMOVED
    }
}
