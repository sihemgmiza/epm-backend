package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "talent_assessments", schema = "review",
        uniqueConstraints = @UniqueConstraint(columnNames = {"campaign_id", "employee_id"}))
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class TalentAssessment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private TalentReviewCampaign campaign;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "assessor_id", nullable = false)
    private UUID assessorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "performance_rating", length = 20)
    private PerformanceRating performanceRating;

    @Column(name = "performance_score")
    private Double performanceScore;

    @Column(name = "performance_justification", columnDefinition = "TEXT")
    private String performanceJustification;

    @Enumerated(EnumType.STRING)
    @Column(name = "potential_rating", length = 20)
    private PotentialRating potentialRating;

    @Column(name = "potential_score")
    private Double potentialScore;

    @Column(name = "potential_justification", columnDefinition = "TEXT")
    private String potentialJustification;

    @Enumerated(EnumType.STRING)
    @Column(name = "nine_box_position", length = 30)
    private NineBoxPosition nineBoxPosition;

    @Enumerated(EnumType.STRING)
    @Column(name = "talent_classification", length = 30)
    private TalentClassification talentClassification;

    @Enumerated(EnumType.STRING)
    @Column(name = "retention_risk", length = 20)
    private RetentionRisk retentionRisk;

    @Column(name = "flight_risk_factors", columnDefinition = "TEXT")
    private String flightRiskFactors;

    @Enumerated(EnumType.STRING)
    @Column(name = "development_focus", length = 30)
    private DevelopmentFocus developmentFocus;

    @Column(name = "development_recommendations", columnDefinition = "TEXT")
    private String developmentRecommendations;

    @Enumerated(EnumType.STRING)
    @Column(name = "promotion_readiness", length = 20)
    private PromotionReadiness promotionReadiness;

    @Column(name = "target_role", length = 200)
    private String targetRole;

    @Column(name = "target_timeline_months")
    private Integer targetTimelineMonths;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private AssessmentStatus status = AssessmentStatus.DRAFT;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "calibrated")
    @Builder.Default
    private Boolean calibrated = false;

    @Column(name = "calibrated_at")
    private LocalDateTime calibratedAt;

    @Column(name = "calibrated_by")
    private UUID calibratedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_performance_rating", length = 20)
    private PerformanceRating originalPerformanceRating;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_potential_rating", length = 20)
    private PotentialRating originalPotentialRating;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_nine_box_position", length = 30)
    private NineBoxPosition originalNineBoxPosition;

    @Column(name = "calibration_notes", columnDefinition = "TEXT")
    private String calibrationNotes;

    @Column(name = "strengths", columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "areas_for_improvement", columnDefinition = "TEXT")
    private String areasForImprovement;

    @Column(name = "manager_comments", columnDefinition = "TEXT")
    private String managerComments;

    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AssessmentCriteria> criteria = new ArrayList<>();

    public enum PerformanceRating {
        BELOW_EXPECTATIONS, MEETS_EXPECTATIONS, EXCEEDS_EXPECTATIONS
    }

    public enum PotentialRating {
        LOW, MODERATE, HIGH
    }

    public enum NineBoxPosition {
        ENIGMA, FUTURE_STAR, STAR,
        INCONSISTENT, KEY_PLAYER, HIGH_PERFORMER,
        UNDERPERFORMER, AVERAGE_PERFORMER, SOLID_PERFORMER
    }

    public enum TalentClassification {
        TOP_TALENT, HIGH_POTENTIAL, KEY_CONTRIBUTOR, SOLID_CONTRIBUTOR,
        DEVELOPING, NEEDS_IMPROVEMENT, NEW_TO_ROLE
    }

    public enum RetentionRisk {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum DevelopmentFocus {
        LEADERSHIP, TECHNICAL_DEPTH, CROSS_FUNCTIONAL, STRATEGIC_THINKING,
        COMMUNICATION, PROJECT_MANAGEMENT, DOMAIN_EXPERTISE
    }

    public enum PromotionReadiness {
        READY_NOW, READY_1_YEAR, READY_2_PLUS_YEARS, NOT_READY
    }

    public enum AssessmentStatus {
        DRAFT, SUBMITTED, CALIBRATED, FINALIZED
    }
}
