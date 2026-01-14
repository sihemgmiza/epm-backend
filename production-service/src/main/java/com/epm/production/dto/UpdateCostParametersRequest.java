package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateCostParametersRequest {
    private Map<String, BigDecimal> hourlyRatesByProfile;
    private BigDecimal overheadCoefficient;
    private BigDecimal exchangeRateTndUsd;
}
