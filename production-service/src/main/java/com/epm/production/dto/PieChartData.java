package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PieChartData {
    private List<String> labels;
    private List<BigDecimal> values;
    private List<String> colors;
}
