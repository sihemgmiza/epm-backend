package com.epm.ram.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "ram_matrices", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RamMatrix extends BaseEntity {

    @Column(name = "matrix_code", nullable = false, unique = true)
    private String matrixCode;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RamMatrixStatus status;

    @Column(name = "criticality_weight", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal criticalityWeight = new BigDecimal("0.30");

    @Column(name = "rarity_weight", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal rarityWeight = new BigDecimal("0.25");

    @Column(name = "impact_weight", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal impactWeight = new BigDecimal("0.20");

    @Column(name = "replacement_weight", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal replacementWeight = new BigDecimal("0.15");

    @Column(name = "trend_weight", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal trendWeight = new BigDecimal("0.10");

    @Column(name = "critical_threshold")
    @Builder.Default
    private Integer criticalThreshold = 80;

    @Column(name = "high_threshold")
    @Builder.Default
    private Integer highThreshold = 60;

    @Column(name = "medium_threshold")
    @Builder.Default
    private Integer mediumThreshold = 40;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "review_date")
    private LocalDate reviewDate;

    @Column(name = "owner_id")
    private UUID ownerId;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @OneToMany(mappedBy = "ramMatrix", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CompetencyRisk> competencyRisks = new ArrayList<>();

    @OneToMany(mappedBy = "ramMatrix", cascade = CascadeType.ALL)
    @Builder.Default
    private List<RiskAlert> alerts = new ArrayList<>();
}
