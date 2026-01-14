package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RamAnalyticsDTO {
    private LocalDateTime generatedAt;
    private BigDecimal organizationRiskScore;
    private BigDecimal riskCoverageRate;
    private BigDecimal mitigationSuccessRate;
    private List<RiskEvolutionPointDTO> riskEvolution;
    private List<DepartmentRiskComparisonDTO> departmentComparison;
    private List<CategoryRiskAnalysisDTO> categoryAnalysis;
    private AlertMetricsDTO alertMetrics;
    private MitigationEffectivenessDTO mitigationEffectiveness;
    private List<RiskPredictionDTO> predictions;
}
