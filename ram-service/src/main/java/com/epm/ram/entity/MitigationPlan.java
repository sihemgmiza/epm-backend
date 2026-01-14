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
@Table(name = "mitigation_plans", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MitigationPlan extends BaseEntity {

    @Column(name = "plan_code", nullable = false, unique = true)
    private String planCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_risk_id", nullable = false)
    private CompetencyRisk competencyRisk;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "objective", length = 1000)
    private String objective;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MitigationStatus status;

    @Column(name = "target_risk_reduction")
    private Integer targetRiskReduction;

    @Column(name = "actual_risk_reduction")
    private Integer actualRiskReduction;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "target_end_date")
    private LocalDate targetEndDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;

    @Column(name = "progress_percentage")
    @Builder.Default
    private Integer progressPercentage = 0;

    @Column(name = "owner_id")
    private UUID ownerId;

    @Column(name = "budget", precision = 15, scale = 2)
    private BigDecimal budget;

    @Column(name = "currency", length = 3)
    @Builder.Default
    private String currency = "EUR";

    @Column(name = "actual_cost", precision = 15, scale = 2)
    private BigDecimal actualCost;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "linked_pdi_ids", columnDefinition = "jsonb")
    private List<UUID> linkedPdiIds;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @OneToMany(mappedBy = "mitigationPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MitigationAction> actions = new ArrayList<>();
}
