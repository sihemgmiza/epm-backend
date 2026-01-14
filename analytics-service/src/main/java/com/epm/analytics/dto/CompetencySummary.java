package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencySummary {
    private int totalCompetencies;
    private int criticalCompetencies;
    private int competenciesWithGaps;
    private BigDecimal averageSkillLevel;
}
