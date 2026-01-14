package com.epm.profile.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeBadgeDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String badgeCode;
    private String badgeName;
    private String badgeType;
    private String badgeLevel;
    private String description;
    private String iconUrl;
    private LocalDate awardedDate;
    private UUID awardedBy;
    private String awardedByName;
    private LocalDate expiryDate;
    private Boolean isActive;
    private Boolean isExpired;
    private Map<String, Object> metadata;
}
