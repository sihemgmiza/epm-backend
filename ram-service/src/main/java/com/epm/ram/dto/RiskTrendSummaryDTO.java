package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskTrendSummaryDTO {
    private String period;
    private BigDecimal averageRiskScore;
    private Integer criticalCount;
    private Integer highCount;
    private Integer mediumCount;
    private Integer lowCount;
}
