package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KeyPersonRiskLinkDTO {
    private UUID id;
    private UUID riskId;
    private UUID competencyRiskId;
    private String competencyCode;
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
    private Integer successorsCount;
    private List<UUID> successorIds;
    private String notes;
    private LocalDateTime createdAt;
}
