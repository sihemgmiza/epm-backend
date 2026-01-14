package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ScenarioCompetencyImpactDTO {
    private UUID competencyId;
    private String competencyName;
    private BigDecimal currentRiskScore;
    private BigDecimal projectedRiskScore;
    private String currentRiskLevel;
    private String projectedRiskLevel;
    private BigDecimal impactDelta;
    private Integer affectedHolders;
    private String impactDescription;
}
