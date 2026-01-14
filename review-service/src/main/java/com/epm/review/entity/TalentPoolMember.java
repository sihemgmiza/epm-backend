package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "talent_pool_members", schema = "review",
        uniqueConstraints = @UniqueConstraint(columnNames = {"pool_id", "employee_id"}))
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class TalentPoolMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pool_id", nullable = false)
    private TalentPool pool;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "added_date", nullable = false)
    private LocalDate addedDate;

    @Column(name = "added_by", nullable = false)
    private UUID addedBy;

    @Column(name = "nomination_reason", columnDefinition = "TEXT")
    private String nominationReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private MemberStatus status = MemberStatus.ACTIVE;

    @Column(name = "exit_date")
    private LocalDate exitDate;

    @Column(name = "exit_reason", length = 200)
    private String exitReason;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "development_plan", columnDefinition = "jsonb")
    private Map<String, Object> developmentPlan;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum MemberStatus {
        ACTIVE, GRADUATED, EXITED, ON_HOLD
    }
}
