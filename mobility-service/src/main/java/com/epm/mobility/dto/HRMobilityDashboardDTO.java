package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HRMobilityDashboardDTO {
    private Integer totalOpenPostings;
    private Integer totalApplications;
    private Integer activeWishes;
    private Integer applicationsPendingReview;
    private Integer pendingApplications;
    private Integer upcomingInterviews;
    private Integer offersExtended;
    private Integer positionsFilled;
    private BigDecimal averageMatchScore;
    private Double averageTimeToFill;
    private java.util.Map<String, Long> applicationsByStatus;
    private java.util.Map<String, Long> postingsByDepartment;
    private List<DepartmentMobilitySummary> departmentSummaries;
    private List<ApplicationDTO> recentApplications;
    private MobilityTrendData trendData;
}
