package com.epm.promotion.entity;

import com.epm.promotion.enums.PromotionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Demande de promotion step ladder
 * Epic 17 - US-PSL-001 à US-PSL-009
 * RG-PSL-04: Maximum 5 compétences peuvent avoir un gap ≥ 2 pour autoriser la promotion
 */
@Entity
@Table(name = "step_promotion",
    indexes = {
        @Index(name = "idx_promo_employee", columnList = "employee_id"),
        @Index(name = "idx_promo_status", columnList = "status"),
        @Index(name = "idx_promo_ladder", columnList = "ladder_id"),
        @Index(name = "idx_promo_proposed_by", columnList = "proposed_by")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StepPromotion {

    public static final int MAX_GAPS_ALLOWED = 5; // RG-PSL-04

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "promotion_code", nullable = false, unique = true, length = 50)
    private String promotionCode;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_name", length = 200)
    private String employeeName;

    @Column(name = "ladder_id", nullable = false)
    private UUID ladderId;

    @Column(name = "ladder_name", length = 200)
    private String ladderName;

    @Column(name = "source_step_id", nullable = false)
    private UUID sourceStepId;

    @Column(name = "source_step_name", length = 100)
    private String sourceStepName;

    @Column(name = "source_step_order")
    private Integer sourceStepOrder;

    @Column(name = "target_step_id", nullable = false)
    private UUID targetStepId;

    @Column(name = "target_step_name", length = 100)
    private String targetStepName;

    @Column(name = "target_step_order")
    private Integer targetStepOrder;

    @Column(name = "evaluation_id")
    private UUID evaluationId; // Lien vers l'évaluation qui a déclenché la proposition

    @Column(name = "proposed_by", nullable = false)
    private UUID proposedBy;

    @Column(name = "proposed_by_name", length = 200)
    private String proposedByName;

    @Column(name = "proposed_at", nullable = false)
    private LocalDateTime proposedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PromotionStatus status;

    @Column(name = "gap_count", nullable = false)
    private Integer gapCount; // Nombre de compétences avec gap ≥ 2

    @Column(name = "adequacy_score", precision = 5, scale = 2)
    private BigDecimal adequacyScore; // Score d'adéquation (0-100%)

    @Column(name = "total_competencies")
    private Integer totalCompetencies;

    @Column(name = "competencies_met")
    private Integer competenciesMet;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gap_details", columnDefinition = "jsonb")
    private List<GapDetail> gapDetails;

    @Column(name = "block_reason", columnDefinition = "TEXT")
    private String blockReason;

    @Column(name = "validation_comment", columnDefinition = "TEXT")
    private String validationComment;

    @Column(name = "validated_by")
    private UUID validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "target_completion_date")
    private LocalDateTime targetCompletionDate;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "completion_comment", columnDefinition = "TEXT")
    private String completionComment;

    @Column(name = "department_id")
    private UUID departmentId;

    @OneToMany(mappedBy = "promotion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<PromotionObjective> objectives = new ArrayList<>();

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
        proposedAt = LocalDateTime.now();
        if (status == null) {
            status = PromotionStatus.PROPOSED;
        }
        if (promotionCode == null) {
            promotionCode = generatePromotionCode();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    private String generatePromotionCode() {
        return String.format("PROMO-%s-%d",
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE),
            System.nanoTime() % 10000);
    }

    /**
     * Vérifier si la promotion est autorisée selon la règle RG-PSL-04
     */
    public boolean isPromotionAllowed() {
        return gapCount != null && gapCount <= MAX_GAPS_ALLOWED;
    }

    /**
     * Calculer le step gap (différence de niveau entre source et target)
     */
    public int getStepGap() {
        if (sourceStepOrder != null && targetStepOrder != null) {
            return targetStepOrder - sourceStepOrder;
        }
        return 0;
    }

    public void addObjective(PromotionObjective objective) {
        objectives.add(objective);
        objective.setPromotion(this);
    }

    /**
     * Vérifier si tous les objectifs sont atteints
     */
    public boolean areAllObjectivesAchieved() {
        if (objectives.isEmpty()) return false;
        return objectives.stream().allMatch(o -> o.getStatus() == PromotionObjective.ObjectiveStatus.ACHIEVED);
    }

    /**
     * Calculer le pourcentage d'objectifs atteints
     */
    public double getObjectivesProgress() {
        if (objectives.isEmpty()) return 0;
        long achieved = objectives.stream()
            .filter(o -> o.getStatus() == PromotionObjective.ObjectiveStatus.ACHIEVED)
            .count();
        return (double) achieved / objectives.size() * 100;
    }

    /**
     * Détail d'un gap de compétence
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GapDetail {
        private UUID competencyId;
        private String competencyName;
        private String category;
        private Integer currentLevel;
        private Integer requiredLevel;
        private Integer gap;
        private boolean critical;
    }
}
