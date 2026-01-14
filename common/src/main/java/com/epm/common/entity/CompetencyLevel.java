package com.epm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "competency_level", indexes = {
    @Index(name = "idx_level_competency", columnList = "competency_id")
})
@Getter @Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyLevel extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id", nullable = false)
    private Competency competency;

    @Column(nullable = false)
    private Integer level;

    @Column(nullable = false, length = 50)
    private String label;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "observable_behaviors", columnDefinition = "TEXT[]")
    private String[] observableBehaviors;

    @Column(name = "evaluation_criteria", columnDefinition = "TEXT[]")
    private String[] evaluationCriteria;
}
