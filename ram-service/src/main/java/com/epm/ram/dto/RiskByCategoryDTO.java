package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskByCategoryDTO {
    private String category;
    private Integer totalRisks;
    private Integer criticalCount;
    private Integer highCount;
    private Integer mediumCount;
    private Integer lowCount;
    private BigDecimal averageRiskScore;
}
