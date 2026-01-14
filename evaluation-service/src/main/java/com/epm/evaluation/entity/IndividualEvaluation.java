package com.epm.evaluation.entity;

import com.epm.evaluation.enums.EvaluationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Évaluation individuelle d'un collaborateur
 * Epic 16 - US-EMI-001: Workflow bipartite Manager ↔ Collaborateur
 */
@Entity
@Table(name = "individual_evaluation", schema = "evaluation",
    indexes = {
        @Index(name = "idx_eval_employee", columnList = "employee_id"),
        @Index(name = "idx_eval_manager", columnList = "manager_id"),
        @Index(name = "idx_eval_status", columnList = "status"),
        @Index(name = "idx_eval_ladder_step", columnList = "ladder_step_id")
    })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndividualEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "evaluation_code", nullable = false, unique = true, length = 50)
    private String evaluationCode;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_name", length = 200)
    private String employeeName;

    @Column(name = "manager_id", nullable = false)
    private UUID managerId;

    @Column(name = "manager_name", length = 200)
    private String managerName;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "ladder_id")
    private UUID ladderId;

    @Column(name = "ladder_step_id")
    private UUID ladderStepId;

    @Column(name = "ladder_step_name", length = 100)
    private String ladderStepName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private EvaluationStatus status;

    @Column(name = "initiated_at", nullable = false)
    private LocalDateTime initiatedAt;

    @Column(name = "self_eval_deadline")
    private LocalDateTime selfEvalDeadline;

    @Column(name = "self_eval_submitted_at")
    private LocalDateTime selfEvalSubmittedAt;

    @Column(name = "mgr_eval_deadline")
    private LocalDateTime mgrEvalDeadline;

    @Column(name = "mgr_eval_submitted_at")
    private LocalDateTime mgrEvalSubmittedAt;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "has_significant_gap")
    private boolean hasSignificantGap = false;

    @Column(name = "max_gap")
    private Integer maxGap;

    @Column(name = "ladder_name", length = 200)
    private String ladderName;

    @Column(name = "self_eval_comment", columnDefinition = "TEXT")
    private String selfEvalComment;

    @Column(name = "mgr_eval_comment", columnDefinition = "TEXT")
    private String mgrEvalComment;

    @Column(name = "consolidation_comment", columnDefinition = "TEXT")
    private String consolidationComment;

    @Column(name = "competencies_with_gap_count")
    private Integer competenciesWithGapCount;

    @OneToMany(mappedBy = "evaluation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EvaluationDetail> details = new ArrayList<>();

    @OneToMany(mappedBy = "evaluation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EvaluationAlert> alerts = new ArrayList<>();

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
        if (initiatedAt == null) initiatedAt = LocalDateTime.now();
        if (status == null) status = EvaluationStatus.DRAFT;
        if (evaluationCode == null) {
            evaluationCode = "EVAL-" + java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-" + (System.nanoTime() % 10000);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addDetail(EvaluationDetail detail) {
        details.add(detail);
        detail.setEvaluation(this);
    }

    public void calculateMaxGap() {
        this.maxGap = details.stream()
            .filter(d -> d.getSelfEvalLevel() != null && d.getManagerEvalLevel() != null)
            .mapToInt(d -> Math.abs(d.getSelfEvalLevel() - d.getManagerEvalLevel()))
            .max().orElse(0);
        this.hasSignificantGap = this.maxGap > 2;
    }

    public void calculateGapStatistics() {
        calculateMaxGap();
        this.competenciesWithGapCount = (int) details.stream()
            .filter(d -> d.getGap() != null && d.getGap() > 0)
            .count();
    }

    public void addAlert(EvaluationAlert alert) {
        alerts.add(alert);
        alert.setEvaluation(this);
    }

    public boolean isSelfEvalOverdue() {
        return selfEvalDeadline != null &&
               selfEvalSubmittedAt == null &&
               LocalDateTime.now().isAfter(selfEvalDeadline);
    }

    public boolean isMgrEvalOverdue() {
        return mgrEvalDeadline != null &&
               mgrEvalSubmittedAt == null &&
               LocalDateTime.now().isAfter(mgrEvalDeadline);
    }
}
