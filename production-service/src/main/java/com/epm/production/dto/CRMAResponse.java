package com.epm.production.dto;

import com.epm.production.enums.CrmaStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CRMAResponse {
    private UUID id;
    private String crmaCode;
    private Integer periodYear;
    private Integer periodMonth;
    private String periodLabel;
    private String scope;
    private UUID scopeId;
    private String scopeName;

    // Capacity
    private Integer workingDays;
    private Integer headcount;
    private BigDecimal etpCount;
    private BigDecimal grossCapacityHours;
    private BigDecimal absenceHours;
    private BigDecimal holidayHours;
    private BigDecimal extraWorkingHours;
    private BigDecimal netCapacityHours;

    // Hours breakdown
    private BigDecimal productHours;
    private BigDecimal clientHours;
    private BigDecimal supportHours;
    private BigDecimal rdHours;
    private BigDecimal internalHours;
    private BigDecimal productiveHours;
    private BigDecimal totalLoggedHours;

    // KPIs
    private BigDecimal productivityRate;
    private BigDecimal occupationRate;
    private BigDecimal availabilityRate;
    private BigDecimal correctionRate;
    private BigDecimal yieldRate;

    // KPI status
    private String productivityStatus;
    private String occupationStatus;
    private String correctionStatus;

    // Valorization
    private BigDecimal directCostTnd;
    private BigDecimal totalCostUsd;

    // Status
    private CrmaStatus status;
    private LocalDateTime generatedAt;
    private LocalDateTime validatedAt;
    private String validatedByName;
}
