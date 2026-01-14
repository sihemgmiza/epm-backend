package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAssessmentRequest {
    private UUID campaignId;
    private UUID employeeId;
    private String performanceRating;
    private Double performanceScore;
    private String performanceJustification;
    private String potentialRating;
    private Double potentialScore;
    private String potentialJustification;
    private String talentClassification;
    private String retentionRisk;
    private String flightRiskFactors;
    private String developmentFocus;
    private String developmentRecommendations;
    private String promotionReadiness;
    private String targetRole;
    private Integer targetTimelineMonths;
    private String strengths;
    private String areasForImprovement;
    private String managerComments;
    private List<AssessmentCriteriaRequest> criteria;
}
