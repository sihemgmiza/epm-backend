package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddCandidateRequest {
    private UUID successionPlanId;
    private UUID employeeId;
    private UUID candidateId;
    private Integer priority;
    private String readiness;
    private String readinessLevel;
    private Integer readinessScore;
    private List<String> developmentActions;
    private List<String> strengths;
    private List<String> developmentNeeds;
    private String notes;
}
