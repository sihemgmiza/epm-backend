package com.epm.career.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "career_progression_history", indexes = {
    @Index(name = "idx_cph_employee", columnList = "employee_id"),
    @Index(name = "idx_cph_date", columnList = "progression_date")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CareerProgressionHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_step_id")
    private CareerLadderStep fromStep;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_step_id", nullable = false)
    private CareerLadderStep toStep;

    @Column(name = "progression_date", nullable = false)
    private LocalDate progressionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "progression_type", nullable = false, length = 30)
    private ProgressionType progressionType;

    @Column(columnDefinition = "TEXT")
    private String justification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by")
    private Employee validatedBy;

    @Column(name = "validation_date")
    private LocalDateTime validationDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "scores_snapshot", columnDefinition = "jsonb")
    private Map<String, Object> scoresSnapshot;

    public enum ProgressionType {
        PROMOTION, LATERAL_MOVE, FILIERE_CHANGE, ENTRY, DEMOTION
    }
}
