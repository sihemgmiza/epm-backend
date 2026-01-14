package com.epm.interview.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "interview", indexes = {
    @Index(name = "idx_interview_employee", columnList = "employee_id"),
    @Index(name = "idx_interview_manager", columnList = "manager_id"),
    @Index(name = "idx_interview_status", columnList = "status"),
    @Index(name = "idx_interview_campaign", columnList = "campaign_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Interview extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private InterviewCampaign campaign;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private InterviewTemplate template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private Employee manager;

    @Column(name = "scheduled_date")
    private LocalDateTime scheduledDate;

    @Column(name = "actual_date")
    private LocalDateTime actualDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InterviewStatus status;

    @Column(name = "employee_preparation_completed")
    @Builder.Default
    private Boolean employeePreparationCompleted = false;

    @Column(name = "manager_preparation_completed")
    @Builder.Default
    private Boolean managerPreparationCompleted = false;

    @Column(name = "overall_rating")
    private Integer overallRating;

    @Column(name = "manager_comments", columnDefinition = "TEXT")
    private String managerComments;

    @Column(name = "employee_comments", columnDefinition = "TEXT")
    private String employeeComments;

    @Column(name = "action_plan", columnDefinition = "TEXT")
    private String actionPlan;

    @OneToMany(mappedBy = "interview", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<InterviewResponse> responses = new ArrayList<>();

    @OneToMany(mappedBy = "interview", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<InterviewSignature> signatures = new ArrayList<>();

    public enum InterviewStatus {
        SCHEDULED, PREPARATION, IN_PROGRESS, PENDING_VALIDATION, VALIDATED, CANCELLED, POSTPONED
    }
}
