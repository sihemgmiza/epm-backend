package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrendAnalysis {
    private String trend;
    private BigDecimal averageValue;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private String forecast;
}
