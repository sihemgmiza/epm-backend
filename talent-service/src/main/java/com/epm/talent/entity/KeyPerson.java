package com.epm.talent.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "key_person", indexes = {
    @Index(name = "idx_kp_employee", columnList = "employee_id"),
    @Index(name = "idx_kp_status", columnList = "status"),
    @Index(name = "idx_kp_global_score", columnList = "global_score")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KeyPerson extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    @Column(name = "criticality_score", precision = 5, scale = 2)
    private BigDecimal criticalityScore;

    @Column(name = "rarity_score", precision = 5, scale = 2)
    private BigDecimal rarityScore;

    @Column(name = "impact_score", precision = 5, scale = 2)
    private BigDecimal impactScore;

    @Column(name = "risk_score", precision = 5, scale = 2)
    private BigDecimal riskScore;

    @Column(name = "global_score", precision = 5, scale = 2)
    private BigDecimal globalScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KeyPersonStatus status;

    @Column(name = "identified_date")
    private LocalDate identifiedDate;

    @Column(name = "last_assessment_date")
    private LocalDate lastAssessmentDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "identified_by")
    private Employee identifiedBy;

    @Column(columnDefinition = "TEXT")
    private String justification;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "score_details", columnDefinition = "jsonb")
    private Map<String, Object> scoreDetails;

    @OneToMany(mappedBy = "keyPerson", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<KeyPersonScoreDetail> scoreHistory = new ArrayList<>();

    @OneToOne(mappedBy = "keyPerson", cascade = CascadeType.ALL, orphanRemoval = true)
    private SuccessionPlan successionPlan;

    @OneToOne(mappedBy = "keyPerson", cascade = CascadeType.ALL, orphanRemoval = true)
    private RetentionPlan retentionPlan;

    public enum KeyPersonStatus {
        IDENTIFIED, CONFIRMED, UNDER_REVIEW, ARCHIVED
    }
}
