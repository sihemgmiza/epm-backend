package com.epm.mobility.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "mobility_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MobilityApplication extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posting_id", nullable = false)
    private JobPosting posting;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "application_code", nullable = false, unique = true)
    private String applicationCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @Column(name = "applied_at", nullable = false)
    private LocalDateTime appliedAt;

    @Column(name = "motivation_letter", length = 4000)
    private String motivationLetter;

    @Column(name = "competency_match_score")
    private Integer competencyMatchScore;

    @Column(name = "experience_match_score")
    private Integer experienceMatchScore;

    @Column(name = "overall_match_score")
    private Integer overallMatchScore;

    @Column(name = "current_manager_id")
    private UUID currentManagerId;

    @Column(name = "manager_approval_status")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ApprovalStatus managerApprovalStatus = ApprovalStatus.PENDING;

    @Column(name = "manager_approval_date")
    private LocalDateTime managerApprovalDate;

    @Column(name = "manager_comment", length = 1000)
    private String managerComment;

    @Column(name = "hr_reviewer_id")
    private UUID hrReviewerId;

    @Column(name = "hr_review_date")
    private LocalDateTime hrReviewDate;

    @Column(name = "hr_comment", length = 1000)
    private String hrComment;

    @Column(name = "interview_scheduled")
    @Builder.Default
    private Boolean interviewScheduled = false;

    @Column(name = "interview_date")
    private LocalDateTime interviewDate;

    @Column(name = "interview_result")
    @Enumerated(EnumType.STRING)
    private InterviewResult interviewResult;

    @Column(name = "interview_notes", length = 2000)
    private String interviewNotes;

    @Column(name = "decision_date")
    private LocalDateTime decisionDate;

    @Column(name = "decision_by")
    private UUID decisionBy;

    @Column(name = "decision_reason", length = 1000)
    private String decisionReason;

    @Column(name = "proposed_start_date")
    private LocalDate proposedStartDate;

    @Column(name = "offer_accepted")
    private Boolean offerAccepted;

    @Column(name = "offer_response_date")
    private LocalDateTime offerResponseDate;

    @Column(name = "offer_sent_date")
    private LocalDateTime offerSentDate;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @Column(name = "resume_url")
    private String resumeUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "additional_documents", columnDefinition = "jsonb")
    private List<String> additionalDocuments;

    @Column(name = "interview_location")
    private String interviewLocation;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "interviewers", columnDefinition = "jsonb")
    private List<UUID> interviewers;

    @Column(name = "interview_feedback", length = 2000)
    private String interviewFeedback;

    @Column(name = "withdrawal_reason", length = 1000)
    private String withdrawalReason;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ApplicationCompetencyMatch> competencyMatches = new ArrayList<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ApplicationHistory> history = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;
}
