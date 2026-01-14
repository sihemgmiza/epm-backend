package com.epm.production.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DispersionResponse {
    private String dimensionType;
    private String periodLabel;
    private List<DispersionItem> items;
    private java.math.BigDecimal totalHours;

    // Stream Line dispersion
    private List<DispersionItem> streamLineDispersion;
    private PieChartData streamLinePieChart;

    // Activity Type dispersion
    private List<DispersionItem> activityTypeDispersion;
    private StackedBarChartData activityTypeChart;

    // Profile dispersion
    private List<DispersionItem> profileDispersion;
}
