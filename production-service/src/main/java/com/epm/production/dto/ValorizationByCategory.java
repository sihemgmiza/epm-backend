package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ValorizationByCategory {
    private String category;
    private String label;
    private BigDecimal hours;
    private BigDecimal costTnd;
    private BigDecimal costUsd;
    private BigDecimal percentage;
}
