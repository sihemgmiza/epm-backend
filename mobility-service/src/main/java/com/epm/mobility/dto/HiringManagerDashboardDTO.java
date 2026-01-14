package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HiringManagerDashboardDTO {
    private UUID managerId;
    private String managerName;
    private List<JobPostingDTO> myPostings;
    private List<MobilityApplicationDTO> pendingReviews;
    private List<MobilityApplicationDTO> upcomingInterviews;
    private PostingStatusSummary postingStatusSummary;
    private Integer totalPostings;
    private Integer openPostings;
    private Integer totalApplications;
    private Integer pendingApprovals;
    private List<JobPostingDTO> postings;
    private List<ApplicationDTO> pendingApprovalApplications;
    private Integer totalCandidates;
    private Integer positionsToFill;
    private Integer positionsFilled;
    private BigDecimal averageTimeToFill;
}
