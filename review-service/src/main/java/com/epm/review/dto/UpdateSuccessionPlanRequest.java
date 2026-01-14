package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSuccessionPlanRequest {
    private java.util.UUID emergencySuccessorId;
    private Integer timelineMonths;
    private String status;
    private String notes;
    private String riskLevel;
    private Boolean isActive;
}
