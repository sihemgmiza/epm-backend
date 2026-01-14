package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateMitigationPlanRequest {
    private String title;
    private String description;
    private String objective;
    private Integer targetRiskReduction;
    private Integer actualRiskReduction;
    private LocalDate startDate;
    private LocalDate targetEndDate;
    private Integer progressPercentage;
    private UUID ownerId;
    private BigDecimal budget;
    private BigDecimal actualCost;
    private List<UUID> linkedPdiIds;
    private Map<String, Object> metadata;
}
