package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KeyPersonRiskSummaryDTO {
    private UUID employeeId;
    private String employeeName;
    private String position;
    private Integer criticalCompetenciesHeld;
    private BigDecimal overallRiskContribution;
    private String departureRisk;
    private Boolean hasSuccessor;
}
