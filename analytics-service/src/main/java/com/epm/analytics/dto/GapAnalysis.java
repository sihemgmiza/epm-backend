package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GapAnalysis {
    private UUID competencyId;
    private String competencyName;
    private int employeesWithGap;
    private BigDecimal averageGap;
    private String priority;
    private String suggestedAction;
}
