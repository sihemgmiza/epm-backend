package com.epm.profile.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeSkillSummaryDTO {
    private UUID employeeId;
    private String employeeName;
    private Integer totalSkills;
    private Integer validatedSkills;
    private Integer keySkills;
    private BigDecimal avgDeclaredLevel;
    private BigDecimal avgValidatedLevel;
    private Integer skillsWithGaps;
    private Map<String, Integer> skillsByCategory;
    private Map<String, Integer> skillsByLevel;
}
