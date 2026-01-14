package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamObjectiveDashboardDTO {
    private UUID managerId;
    private String managerName;
    private UUID cycleId;
    private String cycleName;
    private Integer teamMemberCount;
    private Integer teamSize;
    private Integer membersWithObjectives;
    private Integer totalObjectives;
    private Integer pendingValidation;
    private Integer pendingValidationCount;
    private Integer averageProgress;
    private Double teamAverageProgress;
    private Map<String, Integer> statusDistribution;
    private List<MemberObjectiveSummaryDTO> members;
    private List<EmployeeObjectiveSummaryDTO> employeeSummaries;
    private List<CascadeTreeDTO> cascadeTree;
}
