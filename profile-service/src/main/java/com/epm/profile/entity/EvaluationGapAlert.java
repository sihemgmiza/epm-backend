package com.epm.profile.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "evaluation_gap_alert")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EvaluationGapAlert extends BaseEntity {

    @Column(name = "employee_skill_id", nullable = false)
    private UUID employeeSkillId;

    @Column(name = "gap_value")
    private Integer gapValue;

    @Column(name = "alert_type")
    private String alertType;

    @Column(name = "alert_status")
    @Builder.Default
    private String alertStatus = "ACTIVE";

    @Column(name = "resolution_comment")
    private String resolutionComment;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolved_by")
    private UUID resolvedBy;
}
