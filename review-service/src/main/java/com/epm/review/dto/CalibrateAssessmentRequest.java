package com.epm.review.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalibrateAssessmentRequest {
    private String performanceRating;
    private String potentialRating;
    private String calibrationNotes;
    private String justification;
}
