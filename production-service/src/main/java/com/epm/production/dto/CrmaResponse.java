package com.epm.production.dto;

import com.epm.production.enums.CrmaStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Alias for CRMAResponse with lowercase naming convention
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CrmaResponse {
    private UUID id;
    private String crmaCode;
    private Integer year;
    private Integer periodYear;
    private Integer month;
    private Integer periodMonth;
    private java.time.LocalDate periodStart;
    private java.time.LocalDate periodEnd;
    private String periodLabel;
    private String scope;
    private UUID scopeId;
    private String scopeName;
    private UUID departmentId;
    private String departmentName;

    // Capacity
    private Integer workingDays;
    private Integer headcount;
    private BigDecimal etpCount;
    private BigDecimal headcountEtp;
    private BigDecimal grossCapacityHours;
    private BigDecimal absenceHours;
    private BigDecimal holidayHours;
    private BigDecimal extraWorkingHours;
    private BigDecimal netCapacityHours;

    // Hours breakdown
    private BigDecimal productHours;
    private BigDecimal hoursProduct;
    private BigDecimal clientHours;
    private BigDecimal hoursClient;
    private BigDecimal supportHours;
    private BigDecimal hoursSupport;
    private BigDecimal hoursRd;
    private BigDecimal hoursInternal;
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

    // Stream breakdown
    private java.util.Map<String, BigDecimal> streamBreakdown;

    // Status
    private CrmaStatus status;
    private LocalDateTime generatedAt;
    private LocalDateTime validatedAt;
    private String validatedByName;
}
