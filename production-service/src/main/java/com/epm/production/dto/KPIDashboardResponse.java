package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KPIDashboardResponse {
    private String periodLabel;
    private String scope;
    private String scopeName;

    // Main KPIs with gauges
    private KPIGauge productivityKPI;
    private KPIGauge occupationKPI;
    private KPIGauge availabilityKPI;
    private KPIGauge correctionKPI;
    private KPIGauge yieldKPI;

    // Comparisons
    private BigDecimal productivityVsPrevious;
    private BigDecimal occupationVsPrevious;

    // Summary
    private Integer headcount;
    private BigDecimal etpCount;
    private BigDecimal productiveHours;
    private BigDecimal netCapacityHours;
}
