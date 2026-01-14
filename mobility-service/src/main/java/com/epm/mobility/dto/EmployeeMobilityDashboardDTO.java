package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeMobilityDashboardDTO {
    private UUID employeeId;
    private String employeeName;
    private List<MobilityWishDTO> activeWishes;
    private MobilityWishDTO activeMobilityWish;
    private List<MobilityApplicationDTO> myApplications;
    private List<ApplicationDTO> recentApplications;
    private List<JobPostingMatchDTO> recommendedPostings;
    private ApplicationStatusSummary applicationStatusSummary;
    private Integer totalApplications;
    private Integer activeApplications;
    private Integer pendingApplications;
    private Integer successfulApplications;
    private Integer acceptedApplications;
}
