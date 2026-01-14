package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyTrend {
    private UUID competencyId;
    private String competencyName;
    private String category;
    private List<TrendPoint> dataPoints;
    private Integer currentLevel;
    private Integer targetLevel;
    private Integer startLevel;
    private BigDecimal progressRate;
}
