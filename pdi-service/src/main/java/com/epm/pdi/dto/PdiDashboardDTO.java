package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PdiDashboardDTO {
    private UUID employeeId;
    private Integer year;
    private DevelopmentPlanDTO currentPlan;
    private Integer overallProgress;
    private Integer actionsTotal;
    private Integer actionsCompleted;
    private Integer actionsInProgress;
    private Integer actionsNotStarted;
    private BigDecimal budgetUsed;
    private BigDecimal budgetRemaining;
    private List<DevelopmentActionDTO> upcomingActions;
    private List<DevelopmentActionDTO> overdueActions;
    private List<TrainingRegistrationDTO> upcomingTrainings;
    private List<CompetencyGapDTO> competencyGaps;
}
