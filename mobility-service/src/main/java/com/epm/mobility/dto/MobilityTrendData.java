package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobilityTrendData {
    private List<MonthlyMobilityData> monthlyData;
    private BigDecimal internalFillRate;
    private BigDecimal averageApplicationsPerPosting;
    private BigDecimal successRate;
}
