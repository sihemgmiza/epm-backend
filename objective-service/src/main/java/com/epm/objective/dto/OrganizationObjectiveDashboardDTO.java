package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationObjectiveDashboardDTO {
    private UUID cycleId;
    private String cycleName;
    private Integer year;
    private Integer totalEmployees;
    private Integer employeesWithObjectives;
    private Double participationRate;
    private Integer totalObjectives;
    private Double averageObjectivesPerEmployee;
    private Double globalAverageProgress;
    private Double globalAverageSmartScore;
    private Integer validated;
    private Integer pendingValidation;
    private Integer rejected;
    private Integer onTrack;
    private Integer atRisk;
    private Integer behind;
    private Integer completed;
    private List<DepartmentObjectiveStatsDTO> byDepartment;
    private List<ProgressTrendDTO> progressTrend;
}
