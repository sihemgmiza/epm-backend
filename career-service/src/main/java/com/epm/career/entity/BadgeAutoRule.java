package com.epm.career.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "badge_auto_rule")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BadgeAutoRule extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "badge_code", nullable = false, length = 50)
    private String badgeCode;

    @Column(name = "badge_name", nullable = false, length = 200)
    private String badgeName;

    @Column(name = "badge_icon", length = 100)
    private String badgeIcon;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, length = 30)
    private RuleType ruleType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rule_config", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> ruleConfig;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "priority")
    @Builder.Default
    private Integer priority = 0;

    public enum RuleType {
        COMPETENCY_COUNT, COMPETENCY_LEVEL, CERTIFICATION, EXPERIENCE, PROMOTION, CUSTOM
    }
}
