package com.epm.promotion.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SimulationResponse {
    private UUID employeeId;
    private String employeeName;
    private StepInfo currentStep;
    private StepInfo targetStep;
    private List<CompetencyComparison> realComparisons;
    private List<CompetencyComparison> simulatedComparisons;
    private int realGapCount;
    private int simulatedGapCount;
    private BigDecimal realAdequacyScore;
    private BigDecimal simulatedAdequacyScore;
    private boolean realPromotionAllowed;
    private boolean simulatedPromotionAllowed;
    private List<SuggestedObjective> suggestedObjectives;
    private String simulationNote;
}
