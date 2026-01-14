package com.epm.profile.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "badge_auto_rule")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BadgeAutoRule extends BaseEntity {

    @Column(name = "badge_code", nullable = false, unique = true)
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

    @Column(name = "rule_type", nullable = false)
    private String ruleType;

    @Column(name = "rule_config")
    @JdbcTypeCode(SqlTypes.JSON)
    private String ruleConfig;

    @Column(name = "expiry_days")
    private Integer expiryDays;

    @Column(name = "trigger_conditions")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> triggerConditions;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}
