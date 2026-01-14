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
public class CampaignReportDTO {
    private TalentReviewCampaignDTO campaign;
    private Integer totalParticipants;
    private Integer completedAssessments;
    private Double completionRate;
    private NineBoxMatrixDTO nineBoxDistribution;
    private Map<String, Double> averageScores;
}
