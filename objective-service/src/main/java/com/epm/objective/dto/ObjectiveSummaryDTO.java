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
public class ObjectiveSummaryDTO {
    private UUID id;
    private String title;
    private String status;
    private Integer progressPercentage;
    private Integer weight;
    private Integer smartScore;
    private UUID employeeId;
    private String employeeName;
}
