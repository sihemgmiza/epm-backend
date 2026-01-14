package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RamDashboardDTO {
    private UUID matrixId;
    private UUID ramMatrixId;
    private String matrixName;
    private String matrixStatus;
    private LocalDateTime lastUpdated;
    private Integer totalRisks;
    private Integer totalCompetencies;
    private Integer criticalRisks;
    private Integer highRisks;
    private Integer mediumRisks;
    private Integer lowRisks;
    private Integer activeAlerts;
    private Integer acknowledgedAlerts;
    private Integer urgentAlerts;
    private Integer overdueAlerts;
    private Integer activeMitigationPlans;
    private Integer completedMitigationPlans;
    private Integer onTrackPlans;
    private Integer atRiskPlans;
    private Integer keyPersonsLinked;
    private java.math.BigDecimal averageMitigationProgress;
    private BigDecimal averageRiskScore;
    private BigDecimal riskCoverageRate;
    private BigDecimal mitigationEffectiveness;
    private List<RiskDistributionDTO> riskDistribution;
    private List<RiskByCategoryDTO> riskByCategory;
    private List<CompetencyRiskDTO> topRisks;
    private List<RiskAlertDTO> recentAlerts;
    private List<RiskTrendSummaryDTO> trendSummary;
    private List<HeatmapCellDTO> heatmapData;
}
