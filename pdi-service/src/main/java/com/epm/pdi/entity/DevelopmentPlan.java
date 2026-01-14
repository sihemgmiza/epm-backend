package com.epm.pdi.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "development_plans")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DevelopmentPlan extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "year_value", nullable = false)
    private Integer year;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PlanStatus status = PlanStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PlanType planType = PlanType.ANNUAL;

    @Column(name = "manager_id")
    private UUID managerId;

    @Column(name = "hr_partner_id")
    private UUID hrPartnerId;

    // Validation workflow
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "validated_by")
    private UUID validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "validation_comment", length = 1000)
    private String validationComment;

    // Budget
    @Column(name = "total_budget", precision = 15, scale = 2)
    private BigDecimal totalBudget;

    @Column(name = "spent_budget", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal spentBudget = BigDecimal.ZERO;

    @Column(name = "budget_currency", length = 3)
    @Builder.Default
    private String budgetCurrency = "EUR";

    // Progress
    @Column(name = "overall_progress")
    @Builder.Default
    private Integer overallProgress = 0;

    @Column(name = "actions_total")
    @Builder.Default
    private Integer actionsTotal = 0;

    @Column(name = "actions_completed")
    @Builder.Default
    private Integer actionsCompleted = 0;

    // Links
    @Column(name = "interview_id")
    private UUID interviewId;

    @Column(name = "career_position_id")
    private UUID careerPositionId;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DevelopmentAction> actions = new ArrayList<>();

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DevelopmentObjective> objectives = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    public void recalculateProgress() {
        if (actions == null || actions.isEmpty()) {
            this.overallProgress = 0;
            this.actionsTotal = 0;
            this.actionsCompleted = 0;
            return;
        }

        this.actionsTotal = actions.size();
        this.actionsCompleted = (int) actions.stream()
            .filter(a -> a.getStatus() == ActionStatus.COMPLETED)
            .count();

        int totalWeight = actions.stream().mapToInt(DevelopmentAction::getWeight).sum();
        if (totalWeight > 0) {
            int weightedProgress = actions.stream()
                .mapToInt(a -> a.getProgress() * a.getWeight())
                .sum();
            this.overallProgress = weightedProgress / totalWeight;
        } else {
            this.overallProgress = actionsTotal > 0 ?
                (actionsCompleted * 100 / actionsTotal) : 0;
        }
    }
}
