package com.epm.ram.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "risk_histories", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_risk_id", nullable = false)
    private CompetencyRisk competencyRisk;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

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

    @Column(name = "hhi_index", precision = 5, scale = 4)
    private BigDecimal hhiIndex;

    @Column(name = "key_persons_count")
    private Integer keyPersonsCount;

    @Column(name = "holders_count")
    private Integer holdersCount;

    @Column(name = "change_reason", length = 500)
    private String changeReason;

    @Column(name = "recorded_by")
    private UUID recordedBy;
}
