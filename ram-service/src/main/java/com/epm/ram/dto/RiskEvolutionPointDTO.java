package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskEvolutionPointDTO {
    private LocalDate date;
    private BigDecimal averageRiskScore;
    private Integer criticalCount;
    private Integer highCount;
    private Integer mediumCount;
    private Integer lowCount;
}
