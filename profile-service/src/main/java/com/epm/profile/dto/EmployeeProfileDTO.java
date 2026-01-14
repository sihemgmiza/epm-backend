package com.epm.profile.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeProfileDTO {
    private UUID employeeId;
    private String employeeCode;
    private String fullName;
    private String jobTitle;
    private String department;
    private EmployeeSkillSummaryDTO skillSummary;
    private List<EmployeeSkillDTO> topSkills;
    private List<EmployeeBadgeDTO> badges;
    private List<EmployeeCertificationDTO> certifications;
    private List<EmployeeWishDTO> activeWishes;
    private PracticeScoreSummaryDTO recentPractice;
    private LocalDateTime lastUpdated;
}
