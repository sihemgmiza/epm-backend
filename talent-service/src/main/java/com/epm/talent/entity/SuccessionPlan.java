package com.epm.talent.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "succession_plan")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SuccessionPlan extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "key_person_id", nullable = false, unique = true)
    private KeyPerson keyPerson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlanStatus status;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "emergency_successor_id")
    private UUID emergencySuccessorId;

    @Column(name = "short_term_successor_id")
    private UUID shortTermSuccessorId;

    @Column(name = "long_term_successor_id")
    private UUID longTermSuccessorId;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by")
    private Employee validatedBy;

    @Column(name = "validation_date")
    private LocalDateTime validationDate;

    @OneToMany(mappedBy = "successionPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SuccessionCandidate> candidates = new ArrayList<>();

    public enum PlanStatus {
        DRAFT, ACTIVE, UNDER_REVIEW, COMPLETED, ARCHIVED
    }
}
