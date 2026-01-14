package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Competency;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tag_competency_mapping")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TagCompetencyMapping extends BaseEntity {

    @Column(name = "odoo_tag_id", nullable = false, unique = true)
    private Long odooTagId;

    @Column(name = "odoo_tag_name", nullable = false)
    private String odooTagName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id", nullable = false)
    private Competency competency;

    @Column(name = "confidence_score")
    private BigDecimal confidenceScore;

    @Column(name = "is_auto_mapped")
    private Boolean isAutoMapped = false;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by")
    private Employee validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;
}
