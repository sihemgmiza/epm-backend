package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskTrendDTO {
    private UUID competencyId;
    private String competencyName;
    private List<RiskHistoryDTO> history;
    private String trendDirection;
    private BigDecimal percentageChange;
    private Integer periodMonths;
}
