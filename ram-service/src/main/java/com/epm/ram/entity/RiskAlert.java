package com.epm.ram.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "risk_alerts", schema = "ram")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskAlert extends BaseEntity {

    @Column(name = "alert_code", nullable = false, unique = true)
    private String alertCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ram_matrix_id")
    private RamMatrix ramMatrix;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_risk_id")
    private CompetencyRisk competencyRisk;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private AlertPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AlertStatus status;

    @Column(name = "trigger_condition", length = 500)
    private String triggerCondition;

    @Column(name = "threshold_value")
    private Integer thresholdValue;

    @Column(name = "current_value")
    private Integer currentValue;

    @Column(name = "triggered_at")
    private LocalDateTime triggeredAt;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "acknowledged_by")
    private UUID acknowledgedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolved_by")
    private UUID resolvedBy;

    @Column(name = "resolution_notes", length = 1000)
    private String resolutionNotes;

    @Column(name = "escalation_level")
    @Builder.Default
    private Integer escalationLevel = 0;

    @Column(name = "escalated_at")
    private LocalDateTime escalatedAt;

    @Column(name = "escalated_to")
    private UUID escalatedTo;

    @Column(name = "escalation_reason", length = 1000)
    private String escalationReason;

    @Column(name = "alert_type", length = 50)
    private String alertType;

    @Column(name = "risk_score_at_trigger")
    private java.math.BigDecimal riskScoreAtTrigger;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level_at_trigger", length = 20)
    private RiskLevel riskLevelAtTrigger;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "notification_recipients", columnDefinition = "jsonb")
    private List<UUID> notificationRecipients;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;
}
