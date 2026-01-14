package com.epm.ram.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskTrendAnalysisDTO {
    private UUID matrixId;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Map<String, Object>> trendData;
    private String overallTrend;
    private Integer dataPoints;
}
