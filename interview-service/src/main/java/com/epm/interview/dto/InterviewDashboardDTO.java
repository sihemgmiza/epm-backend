package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewDashboardDTO {
    private Integer totalCampaigns;
    private Integer activeCampaigns;
    private Integer totalInterviews;
    private Integer pendingInterviews;
    private Integer completedInterviews;
    private Integer overdueInterviews;
    private BigDecimal averageRating;
    private Map<String, Integer> interviewsByStatus;
    private Map<String, Integer> interviewsByType;
    private List<CampaignDTO> activeCampaignsList;
}
