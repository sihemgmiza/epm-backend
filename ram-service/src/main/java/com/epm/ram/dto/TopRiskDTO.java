package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TopRiskDTO {
    private UUID competencyRiskId;
    private UUID competencyId;
    private String competencyName;
    private String competencyCode;
    private BigDecimal riskScore;
    private String riskLevel;
    private String trendDirection;
    private Integer keyPersonsCount;
    private Boolean hasMitigationPlan;
    private String mitigationStatus;
}
