package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HRTalentAnalyticsDTO {
    private Integer totalEmployeesReviewed;
    private Integer activeCampaigns;
    private Map<String, Integer> organizationNineBoxDistribution;
    private Map<String, Integer> departmentBreakdown;
    private Double averagePerformanceScore;
    private Double averagePotentialScore;
    private Integer highPotentialPipeline;
    private Integer successionCoverage;
    private Integer criticalRolesWithoutSuccessor;
    private List<TrendDataDTO> performanceTrends;
    private List<TrendDataDTO> potentialTrends;
}
