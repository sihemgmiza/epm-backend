package com.epm.profile.dto;

import lombok.*;

import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BadgeRuleDTO {
    private UUID id;
    private String badgeCode;
    private String badgeName;
    private String badgeType;
    private String badgeLevel;
    private String description;
    private String iconUrl;
    private Map<String, Object> triggerConditions;
    private Boolean isActive;
    private Integer expiryDays;
}
