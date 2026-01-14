package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Alias for KPIDashboardResponse with lowercase naming convention
 * Extended with fields needed by service
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KpiDashboardResponse {
    private Integer year;
    private Integer month;
    private String periodLabel;
    private String scope;
    private String scopeName;

    // Main KPIs with gauges
    private KPIGauge productivityKPI;
    private KPIGauge occupationKPI;
    private KPIGauge availabilityKPI;
    private KPIGauge correctionKPI;
    private KPIGauge yieldKPI;

    // KPI rates
    private BigDecimal productivityRate;
    private BigDecimal occupationRate;
    private BigDecimal availabilityRate;
    private BigDecimal productivityTarget;
    private BigDecimal occupationTarget;

    // Comparisons
    private BigDecimal productivityVsPrevious;
    private BigDecimal occupationVsPrevious;
    private BigDecimal productivityVariation;
    private BigDecimal occupationVariation;

    // Status
    private String productivityStatus;
    private String occupationStatus;

    // Summary
    private Integer headcount;
    private BigDecimal etpCount;
    private BigDecimal productiveHours;
    private BigDecimal netCapacityHours;

    // Distribution
    private Map<String, BigDecimal> streamDistribution;
}
