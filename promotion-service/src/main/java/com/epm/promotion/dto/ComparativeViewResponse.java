package com.epm.promotion.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ComparativeViewResponse {
    private UUID employeeId;
    private String employeeName;
    private StepInfo currentStep;
    private StepInfo targetStep;
    private int stepGap;
    private List<CompetencyComparison> comparisons;
    private int totalCompetencies;
    private int gapCount;
    private BigDecimal adequacyScore;
    private boolean promotionAllowed;
    private String blockReason;
    private List<SuggestedObjective> suggestedObjectives;
}
