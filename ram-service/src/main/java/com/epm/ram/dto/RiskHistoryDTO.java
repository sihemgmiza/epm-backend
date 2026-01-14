package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskHistoryDTO {
    private UUID id;
    private UUID riskId;
    private UUID competencyRiskId;
    private LocalDate snapshotDate;
    private Integer criticalityScore;
    private Integer rarityScore;
    private Integer impactScore;
    private Integer replacementScore;
    private Integer trendScore;
    private BigDecimal overallRiskScore;
    private String riskLevel;
    private BigDecimal hhiIndex;
    private Integer keyPersonsCount;
    private Integer holdersCount;
    private String changeReason;
    private UUID recordedBy;
    private LocalDateTime createdAt;
}
