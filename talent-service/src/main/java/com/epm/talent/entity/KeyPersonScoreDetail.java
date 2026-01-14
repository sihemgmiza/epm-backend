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
@Table(name = "key_person_score_detail")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KeyPersonScoreDetail extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "key_person_id", nullable = false)
    private KeyPerson keyPerson;

    @Enumerated(EnumType.STRING)
    @Column(name = "axis_type", nullable = false, length = 20)
    private AxisType axisType;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "weight_applied", precision = 5, scale = 2)
    private BigDecimal weightApplied;

    @Column(name = "assessment_date", nullable = false)
    private LocalDate assessmentDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "criteria_scores", columnDefinition = "jsonb")
    private Map<String, Object> criteriaScores;

    @Column(columnDefinition = "TEXT")
    private String comments;

    public enum AxisType {
        CRITICALITY, RARITY, IMPACT, RISK
    }
}
