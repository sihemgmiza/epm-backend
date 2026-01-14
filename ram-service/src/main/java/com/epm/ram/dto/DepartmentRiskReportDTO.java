package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DepartmentRiskReportDTO {
    private UUID departmentId;
    private String departmentName;
    private LocalDateTime generatedAt;
    private Integer totalCompetencies;
    private Integer criticalCompetencies;
    private BigDecimal averageRiskScore;
    private BigDecimal riskCoverageRate;
    private Map<String, Integer> riskLevelDistribution;
    private List<TopRiskDTO> topRisks;
    private Integer keyPersonsAtRisk;
    private List<KeyPersonRiskSummaryDTO> keyPersonRiskSummary;
    private Integer activeMitigationPlans;
    private Integer completedMitigationPlans;
    private BigDecimal mitigationProgressAverage;
    private String overallTrend;
    private BigDecimal trendPercentage;
    private List<String> recommendations;
}
