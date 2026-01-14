package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskPredictionDTO {
    private UUID competencyId;
    private String competencyName;
    private BigDecimal currentRiskScore;
    private BigDecimal predictedRiskScore;
    private String predictedTrend;
    private Integer confidencePercentage;
    private String rationale;
}
