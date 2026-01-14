package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuccessionPlanReportDTO {
    private Integer totalPlans;
    private Integer coveredPositions;
    private Integer uncoveredPositions;
    private Map<String, Integer> readinessDistribution;
    private List<SuccessionPlanDTO> criticalPlans;
}
