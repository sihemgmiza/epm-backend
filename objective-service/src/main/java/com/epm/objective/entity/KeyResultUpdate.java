package com.epm.objective.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "key_result_updates", schema = "objectives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeyResultUpdate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "key_result_id", nullable = false)
    private KeyResult keyResult;

    @Column(name = "previous_value", precision = 15, scale = 2)
    private BigDecimal previousValue;

    @Column(name = "new_value", precision = 15, scale = 2, nullable = false)
    private BigDecimal newValue;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(length = 1000)
    private String comment;

    @Column(name = "evidence_url")
    private String evidenceUrl;

    @Column(name = "update_date", nullable = false)
    private LocalDate updateDate;
}
