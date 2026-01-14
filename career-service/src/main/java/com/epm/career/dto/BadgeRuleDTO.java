package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BadgeRuleDTO {
    private UUID id;
    private String name;
    private String badgeCode;
    private String badgeName;
    private String badgeIcon;
    private String ruleType;
    private Map<String, Object> ruleConfig;
    private Boolean isActive;
    private Integer priority;
}
