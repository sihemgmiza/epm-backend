package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "assessment_criteria", schema = "review")
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class AssessmentCriteria extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private TalentAssessment assessment;

    @Column(name = "criteria_name", nullable = false, length = 100)
    private String criteriaName;

    @Enumerated(EnumType.STRING)
    @Column(name = "criteria_type", nullable = false, length = 20)
    private CriteriaType criteriaType;

    @Column(name = "score")
    private Integer score;

    @Column(name = "max_score")
    @Builder.Default
    private Integer maxScore = 5;

    @Column(name = "weight")
    @Builder.Default
    private Double weight = 1.0;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    public enum CriteriaType {
        PERFORMANCE, POTENTIAL, LEADERSHIP, TECHNICAL, BEHAVIORAL
    }
}
