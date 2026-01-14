package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskDistributionDTO {
    private String riskLevel;
    private Integer count;
    private BigDecimal percentage;
    private String color;
}
