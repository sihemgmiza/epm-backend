package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DataSeries {
    private String name;
    private List<BigDecimal> data;
    private String color;
}
