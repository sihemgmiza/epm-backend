package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TeamPdiDashboardDTO {
    private UUID managerId;
    private Integer year;
    private Integer teamMemberCount;
    private Integer plansTotal;
    private Integer plansValidated;
    private Integer plansPendingValidation;
    private Integer teamAverageProgress;
    private BigDecimal teamBudgetAllocated;
    private BigDecimal teamBudgetSpent;
    private List<EmployeePdiSummaryDTO> employeeSummaries;
    private List<DevelopmentActionDTO> actionsNeedingValidation;
}
