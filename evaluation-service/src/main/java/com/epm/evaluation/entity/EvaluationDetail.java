package com.epm.evaluation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Détail d'évaluation par compétence
 * Epic 16 - US-EMI-002/003: Auto-évaluation et évaluation manager
 */
@Entity
@Table(name = "evaluation_detail", schema = "evaluation",
    indexes = {
        @Index(name = "idx_detail_evaluation", columnList = "evaluation_id"),
        @Index(name = "idx_detail_competency", columnList = "competency_id")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationDetail {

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

    @Column(name = "competency_category", length = 50)
    private String competencyCategory; // SOFT, HARD, PRODUCT

    @Column(name = "is_mandatory")
    private boolean mandatory = false;

    @Column(name = "expected_level")
    private Integer expectedLevel; // Niveau attendu selon le ladder

    @Column(name = "current_official_level")
    private Integer currentOfficialLevel; // Dernier niveau validé

    @Column(name = "self_level")
    private Integer selfLevel; // Auto-évaluation

    @Column(name = "self_comment", columnDefinition = "TEXT")
    private String selfComment;

    @Column(name = "self_evaluated_at")
    private LocalDateTime selfEvaluatedAt;

    @Column(name = "manager_level")
    private Integer managerLevel; // Évaluation manager

    @Column(name = "manager_comment", columnDefinition = "TEXT")
    private String managerComment;

    @Column(name = "manager_evaluated_at")
    private LocalDateTime managerEvaluatedAt;

    @Column(name = "final_level")
    private Integer finalLevel; // Niveau consolidé final

    @Column(name = "final_comment", columnDefinition = "TEXT")
    private String finalComment;

    @Column(name = "gap")
    private Integer gap; // Écart entre self et manager

    @Column(name = "gap_vs_expected")
    private Integer gapVsExpected; // Écart entre final et expected

    @Column(name = "requires_development")
    private boolean requiresDevelopment = false;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Calculer l'écart entre auto-évaluation et évaluation manager
     */
    public void calculateGap() {
        if (selfLevel != null && managerLevel != null) {
            this.gap = Math.abs(selfLevel - managerLevel);
        }
    }

    /**
     * Calculer l'écart entre le niveau final et le niveau attendu
     */
    public void calculateGapVsExpected() {
        if (finalLevel != null && expectedLevel != null) {
            this.gapVsExpected = expectedLevel - finalLevel;
            this.requiresDevelopment = this.gapVsExpected > 0;
        }
    }

    /**
     * Vérifier si l'écart est significatif (> 2 niveaux)
     * RG-COMP-03: Écart > 2 niveaux → alerte RH
     */
    public boolean hasSignificantGap() {
        return gap != null && gap > 2;
    }

    // Alias methods for compatibility
    public Integer getSelfEvalLevel() {
        return selfLevel;
    }

    public Integer getManagerEvalLevel() {
        return managerLevel;
    }
}
