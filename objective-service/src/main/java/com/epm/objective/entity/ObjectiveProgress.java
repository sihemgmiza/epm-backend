package com.epm.objective.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "objective_progress", schema = "objectives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveProgress extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "objective_id", nullable = false)
    private Objective objective;

    @Column(name = "progress_date", nullable = false)
    private LocalDate progressDate;

    @Column(name = "previous_value", precision = 15, scale = 2)
    private BigDecimal previousValue;

    @Column(name = "current_value", precision = 15, scale = 2)
    private BigDecimal currentValue;

    @Column(name = "previous_percentage")
    private Integer previousPercentage;

    @Column(name = "current_percentage", nullable = false)
    private Integer currentPercentage;

    @Enumerated(EnumType.STRING)
    @Column(name = "progress_type", nullable = false)
    private ProgressType progressType;

    @Column(length = 2000)
    private String comment;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "evidence_url")
    private String evidenceUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> attachments;
}
