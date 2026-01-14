package com.epm.ram.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "risk_scenarios", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskScenario extends BaseEntity {

    @Column(name = "scenario_code", nullable = false, unique = true)
    private String scenarioCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ram_matrix_id", nullable = false)
    private RamMatrix ramMatrix;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "scenario_type")
    private String scenarioType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parameters", columnDefinition = "jsonb")
    private Map<String, Object> parameters;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "impact_analysis", columnDefinition = "jsonb")
    private Map<String, Object> impactAnalysis;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "affected_competencies", columnDefinition = "jsonb")
    private List<UUID> affectedCompetencies;

    @Column(name = "overall_impact_score", precision = 5, scale = 2)
    private BigDecimal overallImpactScore;

    @Column(name = "probability_percentage")
    private Integer probabilityPercentage;

    @Column(name = "simulated_at")
    private LocalDateTime simulatedAt;

    @Column(name = "simulated_by")
    private UUID simulatedBy;

    @Column(name = "is_baseline")
    @Builder.Default
    private Boolean isBaseline = false;

    @Column(name = "notes", length = 2000)
    private String notes;
}
