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
public class EmployeeObjectiveSummaryDTO {
    private UUID employeeId;
    private String employeeName;
    private Integer objectiveCount;
    private Integer completedCount;
    private Integer averageProgress;
    private Integer totalWeight;
    private Integer pendingValidation;
}
