package com.epm.mobility.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "posting_competencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostingCompetency extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posting_id", nullable = false)
    private JobPosting posting;

    @Column(name = "competency_id", nullable = false)
    private UUID competencyId;

    @Column(name = "competency_name")
    private String competencyName;

    @Column(name = "required_level", nullable = false)
    private Integer requiredLevel;

    @Column(name = "is_mandatory")
    @Builder.Default
    private Boolean isMandatory = true;

    @Column(name = "weight")
    @Builder.Default
    private Integer weight = 100;

    public Boolean getMandatory() {
        return isMandatory;
    }

    public void setMandatory(Boolean mandatory) {
        this.isMandatory = mandatory;
    }

    // Custom builder extension to support 'mandatory' instead of 'isMandatory'
    public static class PostingCompetencyBuilder {
        public PostingCompetencyBuilder mandatory(Boolean mandatory) {
            this.isMandatory$value = mandatory;
            this.isMandatory$set = true;
            return this;
        }
    }
}
