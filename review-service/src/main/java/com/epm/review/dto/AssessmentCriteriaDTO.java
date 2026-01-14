package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentCriteriaDTO {
    private UUID id;
    private UUID assessmentId;
    private String criteriaName;
    private String criteriaType;
    private Integer score;
    private Integer maxScore;
    private Double weight;
    private String comments;
}
