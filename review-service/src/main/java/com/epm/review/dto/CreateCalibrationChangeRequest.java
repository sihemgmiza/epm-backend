package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCalibrationChangeRequest {
    private UUID sessionId;
    private UUID assessmentId;
    private UUID changedBy;
    private String changeType;
    private String previousValue;
    private String newValue;
    private Integer previousPerformanceRating;
    private Integer newPerformanceRating;
    private Integer previousPotentialRating;
    private Integer newPotentialRating;
    private String justification;
}
