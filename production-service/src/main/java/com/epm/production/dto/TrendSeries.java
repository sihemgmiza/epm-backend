package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrendSeries {
    private String name;
    private List<BigDecimal> values;
    private String color;
    private boolean isTarget;
}
