package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalentReviewDashboardDTO {
    private UUID campaignId;
    private String campaignName;
    private String campaignStatus;
    private Integer totalEmployees;
    private Integer assessmentsCompleted;
    private Integer assessmentsPending;
    private Double completionRate;
    private Integer calibrationSessionsTotal;
    private Integer calibrationSessionsCompleted;
    private Map<String, Integer> nineBoxDistribution;
    private Map<String, Integer> talentClassificationDistribution;
    private Map<String, Integer> retentionRiskDistribution;
    private Map<String, Integer> promotionReadinessDistribution;
    private List<TalentAssessmentDTO> recentAssessments;
    private List<CalibrationSessionDTO> upcomingSessions;
}
