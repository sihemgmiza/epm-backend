package com.epm.ram.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "key_person_risk_links", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class KeyPersonRiskLink extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_risk_id", nullable = false)
    private CompetencyRisk competencyRisk;

    @Column(name = "key_person_id", nullable = false)
    private UUID keyPersonId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "key_person_score", precision = 5, scale = 2)
    private BigDecimal keyPersonScore;

    @Column(name = "criticality_score", precision = 5, scale = 2)
    private BigDecimal criticalityScore;

    @Column(name = "rarity_score", precision = 5, scale = 2)
    private BigDecimal rarityScore;

    @Column(name = "impact_score", precision = 5, scale = 2)
    private BigDecimal impactScore;

    @Column(name = "risk_score", precision = 5, scale = 2)
    private BigDecimal riskScore;

    @Column(name = "competency_level")
    private Integer competencyLevel;

    @Column(name = "departure_risk")
    private String departureRisk;

    @Column(name = "succession_status")
    private String successionStatus;

    @Column(name = "has_successor")
    @Builder.Default
    private Boolean hasSuccessor = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "successor_ids", columnDefinition = "jsonb")
    private List<UUID> successorIds;

    @Column(name = "notes", length = 1000)
    private String notes;
}
