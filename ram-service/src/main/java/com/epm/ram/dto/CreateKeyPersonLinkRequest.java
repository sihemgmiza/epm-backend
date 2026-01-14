package com.epm.ram.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateKeyPersonLinkRequest {
    private UUID keyPersonId;
    private UUID employeeId;
    private String employeeName;
    private BigDecimal keyPersonScore;
    private BigDecimal criticalityScore;
    private BigDecimal rarityScore;
    private BigDecimal impactScore;
    private BigDecimal riskScore;
    private Integer competencyLevel;
    private String departureRisk;
    private String successionStatus;
    private Boolean hasSuccessor;
    private List<UUID> successorIds;
    private String notes;
}
