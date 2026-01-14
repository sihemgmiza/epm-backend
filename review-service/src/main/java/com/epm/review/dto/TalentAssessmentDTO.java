package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalentAssessmentDTO {
    private UUID id;
    private UUID campaignId;
    private String campaignName;
    private UUID employeeId;
    private String employeeName;
    private UUID assessorId;
    private String assessorName;
    private String performanceRating;
    private Double performanceScore;
    private String performanceJustification;
    private String potentialRating;
    private Double potentialScore;
    private String potentialJustification;
    private String nineBoxPosition;
    private String talentClassification;
    private String retentionRisk;
    private String flightRiskFactors;
    private String developmentFocus;
    private String developmentRecommendations;
    private String promotionReadiness;
    private String targetRole;
    private Integer targetTimelineMonths;
    private String status;
    private LocalDateTime submittedAt;
    private Boolean calibrated;
    private LocalDateTime calibratedAt;
    private UUID calibratedBy;
    private String originalPerformanceRating;
    private String originalPotentialRating;
    private String originalNineBoxPosition;
    private String calibrationNotes;
    private String strengths;
    private String areasForImprovement;
    private String managerComments;
    private List<AssessmentCriteriaDTO> criteria;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
