package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CycleStatistics {
    private Integer totalEmployees;
    private Integer employeesWithObjectives;
    private Integer totalObjectives;
    private Integer validatedObjectives;
    private Integer pendingValidation;
    private Double averageProgress;
    private Integer onTrack;
    private Integer atRisk;
    private Integer behind;
    private Integer completed;
}
