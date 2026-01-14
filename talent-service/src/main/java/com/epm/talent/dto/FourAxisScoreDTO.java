package com.epm.talent.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FourAxisScoreDTO {
    private BigDecimal criticalityScore;
    private BigDecimal criticalityWeight;
    private BigDecimal rarityScore;
    private BigDecimal rarityWeight;
    private BigDecimal impactScore;
    private BigDecimal impactWeight;
    private BigDecimal riskScore;
    private BigDecimal riskWeight;
    private BigDecimal globalScore;
    private String classification;
}
