package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TurnoverPredictionResponse {
    private LocalDate predictionDate;
    private List<AtRiskEmployee> atRiskEmployees;
    private BigDecimal overallRiskScore;
    private List<RiskFactor> topRiskFactors;
}
