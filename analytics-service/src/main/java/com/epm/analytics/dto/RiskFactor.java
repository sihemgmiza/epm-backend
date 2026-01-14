package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskFactor {
    private String factor;
    private BigDecimal impact;
    private int affectedCount;
}
