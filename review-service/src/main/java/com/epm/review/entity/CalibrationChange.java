package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "calibration_changes", schema = "review")
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class CalibrationChange extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private CalibrationSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private TalentAssessment assessment;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_performance", length = 20)
    private TalentAssessment.PerformanceRating originalPerformance;

    @Enumerated(EnumType.STRING)
    @Column(name = "calibrated_performance", length = 20)
    private TalentAssessment.PerformanceRating calibratedPerformance;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_potential", length = 20)
    private TalentAssessment.PotentialRating originalPotential;

    @Enumerated(EnumType.STRING)
    @Column(name = "calibrated_potential", length = 20)
    private TalentAssessment.PotentialRating calibratedPotential;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_nine_box", length = 30)
    private TalentAssessment.NineBoxPosition originalNineBox;

    @Enumerated(EnumType.STRING)
    @Column(name = "calibrated_nine_box", length = 30)
    private TalentAssessment.NineBoxPosition calibratedNineBox;

    @Column(name = "justification", nullable = false, columnDefinition = "TEXT")
    private String justification;

    @Column(name = "changed_by", nullable = false)
    private UUID changedBy;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;
}
