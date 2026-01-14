package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyStats {
    private UUID competencyId;
    private String competencyName;
    private String category;
    private int employeesWithSkill;
    private BigDecimal averageLevel;
    private BigDecimal coverageRate;
    private boolean isCritical;
}
