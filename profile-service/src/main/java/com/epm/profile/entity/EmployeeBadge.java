package com.epm.profile.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "employee_badge")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmployeeBadge extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "badge_code", nullable = false)
    private String badgeCode;

    @Column(name = "badge_name", nullable = false)
    private String badgeName;

    @Column(name = "badge_type")
    private String badgeType;

    @Column(name = "badge_level")
    private String badgeLevel;

    @Column
    private String description;

    @Column(name = "icon_url")
    private String iconUrl;

    @Column(name = "awarded_date", nullable = false)
    private LocalDate awardedDate;

    @Column(name = "awarded_by")
    private UUID awardedBy;

    @Column(name = "awarded_reason")
    private String awardedReason;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "is_auto_awarded")
    private Boolean isAutoAwarded = false;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_visible")
    private Boolean isVisible = true;

    @Column(name = "metadata")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> metadata;

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }
}
