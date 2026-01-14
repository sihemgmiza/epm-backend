package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DispersionItem {
    private String category;
    private String categoryLabel;
    private String label;
    private BigDecimal hours;
    private BigDecimal percentage;
    private BigDecimal vsPrevious;
    private String trend;
}
