package com.epm.ram.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "mitigation_actions", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MitigationAction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mitigation_plan_id", nullable = false)
    private MitigationPlan mitigationPlan;

    @Column(name = "action_order")
    private Integer actionOrder;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private MitigationActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MitigationStatus status;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Column(name = "progress_percentage")
    @Builder.Default
    private Integer progressPercentage = 0;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "outcome", length = 1000)
    private String outcome;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "target_employees", columnDefinition = "jsonb")
    private List<UUID> targetEmployees;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;
}
