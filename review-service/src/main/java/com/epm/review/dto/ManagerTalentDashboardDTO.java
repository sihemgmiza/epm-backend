package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerTalentDashboardDTO {
    private UUID managerId;
    private Integer teamSize;
    private Integer assessmentsCompleted;
    private Integer assessmentsPending;
    private Map<String, Integer> teamNineBoxDistribution;
    private Integer highPotentialCount;
    private Integer topPerformerCount;
    private Integer retentionRiskCount;
    private List<TalentAssessmentDTO> teamAssessments;
    private List<SuccessionPlanDTO> successionPlans;
}
