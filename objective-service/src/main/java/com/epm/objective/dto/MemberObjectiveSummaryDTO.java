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
public class MemberObjectiveSummaryDTO {
    private UUID employeeId;
    private String employeeName;
    private String position;
    private Integer objectiveCount;
    private Integer totalWeight;
    private Double averageProgress;
    private Integer pendingValidation;
    private Integer atRisk;
    private Double averageSmartScore;
}
