package com.epm.mobility.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "application_competency_matches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationCompetencyMatch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private MobilityApplication application;

    @Column(name = "competency_id", nullable = false)
    private UUID competencyId;

    @Column(name = "competency_name")
    private String competencyName;

    @Column(name = "required_level", nullable = false)
    private Integer requiredLevel;

    @Column(name = "employee_level")
    private Integer employeeLevel;

    @Column(name = "gap")
    private Integer gap;

    @Column(name = "is_mandatory")
    private Boolean isMandatory;

    @Column(name = "match_percentage")
    private Integer matchPercentage;
}
