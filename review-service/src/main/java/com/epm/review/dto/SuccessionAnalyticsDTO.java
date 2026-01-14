package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuccessionAnalyticsDTO {
    private Integer totalPlans;
    private Integer criticalRoles;
    private Integer rolesWithSuccessor;
    private Integer rolesWithoutSuccessor;
    private Double coverageRate;
    private Integer readyNowCandidates;
    private Integer developingCandidates;
    private Map<String, Integer> plansByCriticality;
    private Map<String, Integer> plansByRiskLevel;
    private List<SuccessionPlanDTO> atRiskPlans;
}
