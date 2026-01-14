package com.epm.production.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrendResponse {
    private Integer year;
    private List<String> periods;
    private List<TrendSeries> series;
    private List<MonthlyKpi> monthlyData;
    private java.math.BigDecimal averageProductivity;
    private String trend;
    private TrendAnalysis analysis;
}
