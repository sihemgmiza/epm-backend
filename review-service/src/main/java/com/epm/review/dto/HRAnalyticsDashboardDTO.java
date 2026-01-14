package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HRAnalyticsDashboardDTO {
    private Integer totalEmployees;
    private Integer totalAssessments;
    private Integer pendingCalibrations;
    private Integer activeCampaigns;
    private NineBoxMatrixDTO organizationNineBox;
    private Map<String, Integer> talentDistribution;
    private Map<String, Integer> retentionRisks;
}
