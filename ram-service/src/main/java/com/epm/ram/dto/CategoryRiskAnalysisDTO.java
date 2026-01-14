package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CategoryRiskAnalysisDTO {
    private String category;
    private Integer competencyCount;
    private BigDecimal averageRiskScore;
    private Integer criticalCount;
    private BigDecimal hhiAverage;
    private Integer keyPersonsCount;
}
