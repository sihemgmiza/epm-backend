package com.epm.talent.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "retention_plan")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RetentionPlan extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "key_person_id", nullable = false, unique = true)
    private KeyPerson keyPerson;

    @Column(name = "flight_risk_level", length = 20)
    private String flightRiskLevel;

    @Column(name = "flight_risk_score", precision = 5, scale = 2)
    private BigDecimal flightRiskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlanStatus status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "retention_actions", columnDefinition = "jsonb")
    private List<Map<String, Object>> retentionActions;

    @Column(name = "review_date")
    private LocalDate reviewDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public enum PlanStatus {
        DRAFT, ACTIVE, UNDER_REVIEW, COMPLETED
    }
}
