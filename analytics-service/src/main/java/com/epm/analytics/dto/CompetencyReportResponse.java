package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyReportResponse {
    private UUID departmentId;
    private String departmentName;
    private LocalDate reportDate;
    private List<CompetencyStats> competencyStats;
    private List<GapAnalysis> topGaps;
    private Map<String, BigDecimal> categoryDistribution;
}
