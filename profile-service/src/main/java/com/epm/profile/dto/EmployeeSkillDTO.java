package com.epm.profile.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeSkillDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private UUID competencyId;
    private String competencyCode;
    private String competencyName;
    private String categoryName;
    private String domainName;
    private Integer declaredLevel;
    private Integer validatedLevel;
    private Integer effectiveLevel;
    private Integer gap;
    private UUID validatedBy;
    private String validatedByName;
    private LocalDateTime validatedAt;
    private String validationComment;
    private Boolean isKeySkill;
    private Integer yearsExperience;
    private LocalDate lastUsedDate;
    private List<Map<String, Object>> evidence;
    private String notes;
    private BigDecimal practiceScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
