package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MitigationEffectivenessDTO {
    private Integer totalPlans;
    private Integer completedPlans;
    private BigDecimal completionRate;
    private BigDecimal averageRiskReduction;
    private BigDecimal targetVsActualReduction;
    private Integer onTimePlans;
    private Integer delayedPlans;
}
