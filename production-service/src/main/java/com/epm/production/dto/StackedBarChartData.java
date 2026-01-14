package com.epm.production.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StackedBarChartData {
    private List<String> labels;
    private List<DataSeries> series;
}
