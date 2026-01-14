package com.epm.ram.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "competency_risks", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyRisk extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ram_matrix_id", nullable = false)
    private RamMatrix ramMatrix;

    @Column(name = "competency_id", nullable = false)
    private UUID competencyId;

    @Column(name = "competency_code")
    private String competencyCode;

    @Column(name = "competency_name")
    private String competencyName;

    @Column(name = "criticality_score")
    private Integer criticalityScore;

    @Column(name = "rarity_score")
    private Integer rarityScore;

    @Column(name = "impact_score")
    private Integer impactScore;

    @Column(name = "replacement_score")
    private Integer replacementScore;

    @Column(name = "trend_score")
    private Integer trendScore;

    @Column(name = "overall_risk_score", precision = 5, scale = 2)
    private BigDecimal overallRiskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level")
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "trend_direction")
    private TrendDirection trendDirection;

    @Column(name = "hhi_index", precision = 5, scale = 4)
    private BigDecimal hhiIndex;

    @Column(name = "key_persons_count")
    private Integer keyPersonsCount;

    @Column(name = "holders_count")
    private Integer holdersCount;

    @Column(name = "criticality_justification", length = 1000)
    private String criticalityJustification;

    @Column(name = "impact_justification", length = 1000)
    private String impactJustification;

    @Column(name = "replacement_justification", length = 1000)
    private String replacementJustification;

    @Column(name = "notes", length = 2000)
    private String notes;

    @Column(name = "last_assessed_at")
    private LocalDateTime lastAssessedAt;

    @Column(name = "assessed_by")
    private UUID assessedBy;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Column(name = "is_critical_competency")
    @Builder.Default
    private Boolean isCriticalCompetency = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "key_person_ids", columnDefinition = "jsonb")
    private List<UUID> keyPersonIds;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @OneToMany(mappedBy = "competencyRisk", cascade = CascadeType.ALL)
    @Builder.Default
    private List<MitigationPlan> mitigationPlans = new ArrayList<>();

    @OneToMany(mappedBy = "competencyRisk", cascade = CascadeType.ALL)
    @Builder.Default
    private List<RiskHistory> riskHistories = new ArrayList<>();
}
