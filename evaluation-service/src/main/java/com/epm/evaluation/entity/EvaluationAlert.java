package com.epm.evaluation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Alerte RH pour écart significatif
 * Epic 16 - US-EMI-007: Alertes écart > 2 niveaux
 * RG-COMP-03: Écart > 2 niveaux auto-évaluation/manager → alerte RH automatique
 */
@Entity
@Table(name = "evaluation_alert", schema = "evaluation",
    indexes = {
        @Index(name = "idx_alert_evaluation", columnList = "evaluation_id"),
        @Index(name = "idx_alert_status", columnList = "status"),
        @Index(name = "idx_alert_hrbp", columnList = "hrbp_id")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluation_id", nullable = false)
    private IndividualEvaluation evaluation;

    @Column(name = "competency_id", nullable = false)
    private UUID competencyId;

    @Column(name = "competency_name", nullable = false, length = 200)
    private String competencyName;

    @Column(name = "self_level", nullable = false)
    private Integer selfLevel;

    @Column(name = "manager_level", nullable = false)
    private Integer managerLevel;

    @Column(name = "gap", nullable = false)
    private Integer gap;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AlertStatus status;

    @Column(name = "hrbp_id")
    private UUID hrbpId;

    @Column(name = "hrbp_name", length = 200)
    private String hrbpName;

    @Column(name = "alerted_at", nullable = false)
    private LocalDateTime alertedAt;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolution_comment", columnDefinition = "TEXT")
    private String resolutionComment;

    @Column(name = "email_sent")
    private boolean emailSent = false;

    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (alertedAt == null) {
            alertedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = AlertStatus.NEW;
        }
    }

    public void acknowledge(UUID hrbpId, String hrbpName) {
        this.status = AlertStatus.IN_PROGRESS;
        this.hrbpId = hrbpId;
        this.hrbpName = hrbpName;
        this.acknowledgedAt = LocalDateTime.now();
    }

    public void resolve(String comment) {
        this.status = AlertStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
        this.resolutionComment = comment;
    }

    public enum AlertStatus {
        NEW("Nouveau"),
        IN_PROGRESS("En cours"),
        RESOLVED("Résolu");

        private final String label;

        AlertStatus(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}
