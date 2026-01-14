package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LadderStepDTO {
    private UUID id;
    private UUID ladderId;
    private String ladderName;
    private String name;
    private String description;
    private Integer stepOrder;
    private Integer minDurationMonths;
    private BigDecimal salaryRangeMin;
    private BigDecimal salaryRangeMax;
    private Boolean isEntryPoint;
    private Boolean isTerminal;
    private Integer employeeCount;
    private List<StepCompetencyDTO> requiredCompetencies;
}
