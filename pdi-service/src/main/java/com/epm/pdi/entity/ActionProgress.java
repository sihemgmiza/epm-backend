package com.epm.pdi.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "action_progress")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ActionProgress extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_id", nullable = false)
    private DevelopmentAction action;

    @Column(name = "progress_date", nullable = false)
    private LocalDate progressDate;

    @Column(name = "previous_progress")
    private Integer previousProgress;

    @Column(name = "new_progress", nullable = false)
    private Integer newProgress;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private ActionStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private ActionStatus newStatus;

    @Column(length = 2000)
    private String comment;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "evidence_url")
    private String evidenceUrl;
}
