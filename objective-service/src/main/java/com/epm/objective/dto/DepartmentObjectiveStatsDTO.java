package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentObjectiveStatsDTO {
    private UUID departmentId;
    private String departmentName;
    private Integer employeeCount;
    private Integer objectiveCount;
    private Double averageProgress;
    private Double participationRate;
    private Integer atRisk;
}
