package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskCalculationResultDTO {
    private UUID competencyRiskId;
    private BigDecimal overallRiskScore;
    private String riskLevel;
    private String previousRiskLevel;
    private String trendDirection;
    private Boolean levelChanged;
    private Map<String, BigDecimal> weightedScores;
}
