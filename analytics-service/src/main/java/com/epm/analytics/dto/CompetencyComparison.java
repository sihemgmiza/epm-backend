package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyComparison {
    private UUID competencyId;
    private String competencyName;
    private Map<UUID, Integer> employeeLevels;
    private BigDecimal averageLevel;
    private Integer maxLevel;
    private Integer minLevel;
}
