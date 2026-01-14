package com.epm.pdi.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "training_registrations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrainingRegistration extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private TrainingSession session;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "action_id")
    private UUID actionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RegistrationStatus status = RegistrationStatus.PENDING;

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "attended")
    @Builder.Default
    private Boolean attended = false;

    @Column(name = "completion_score")
    private Integer completionScore;

    @Column(name = "certification_obtained")
    @Builder.Default
    private Boolean certificationObtained = false;

    @Column(name = "feedback_rating")
    private Integer feedbackRating;

    @Column(name = "feedback_comment", length = 2000)
    private String feedbackComment;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;
}
