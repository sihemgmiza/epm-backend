package com.epm.profile.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "employee_wish")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmployeeWish extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "wish_type", nullable = false)
    private WishType wishType;

    @Column(name = "target_value")
    private String targetValue;

    @Column
    private Integer priority;

    @Column
    private String motivation;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "manager_comment")
    private String managerComment;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
}
