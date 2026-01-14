package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MonthlyKpi {
    private Integer month;
    private String monthName;
    private BigDecimal productivityRate;
    private BigDecimal occupationRate;
    private BigDecimal availabilityRate;
    private Integer headcount;
}
