package com.epm.review.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentCriteriaRequest {
    private String criteriaName;
    private String criteriaType;
    private Integer score;
    private Integer maxScore;
    private Double weight;
    private String comments;
}
