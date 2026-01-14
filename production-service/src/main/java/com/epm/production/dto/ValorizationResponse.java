package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ValorizationResponse {
    private Integer year;
    private Integer month;
    private String periodLabel;
    private String scope;
    private String scopeName;

    // Cost breakdown
    private BigDecimal directCostTnd;
    private BigDecimal costDirectTnd;
    private BigDecimal overheadCostTnd;
    private BigDecimal costOverheadTnd;
    private BigDecimal overheadTnd;
    private BigDecimal totalCostTnd;
    private BigDecimal costTotalTnd;
    private BigDecimal totalCostUsd;
    private BigDecimal costTotalUsd;

    // Per unit metrics
    private BigDecimal costPerHourTnd;
    private BigDecimal costPerHourUsd;
    private BigDecimal costPerEtpTnd;
    private BigDecimal costPerEtpUsd;

    // By Stream Line
    private List<ValorizationByCategory> byStreamLine;

    // By Department
    private List<ValorizationByCategory> byDepartment;

    // Cost by stream
    private java.util.Map<String, BigDecimal> costByStream;

    // Comparison
    private BigDecimal vsPreviousMonth;
    private BigDecimal vsBudget;

    // Parameters used
    private BigDecimal overheadCoefficient;
    private BigDecimal exchangeRateTndUsd;
}
