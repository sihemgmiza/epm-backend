package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KPIGauge {
    private String name;
    private BigDecimal value;
    private BigDecimal target;
    private String status;
    private BigDecimal vsTarget;
    private BigDecimal vsPrevious;
}
