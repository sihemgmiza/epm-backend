package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HrDashboardResponse {
    private LocalDateTime generatedAt;
    private Integer totalHeadcount;
    private BigDecimal turnoverRate;
    private Integer averageAge;
    private Integer averageTenure;

    private CampaignSummary activeCampaigns;
    private TalentSummary talents;
    private CompetencySummary competencies;
    private List<AlertItem> criticalAlerts;
    private List<DepartmentStats> departmentBreakdown;
}
