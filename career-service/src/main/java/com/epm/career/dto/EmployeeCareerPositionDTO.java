package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeCareerPositionDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String employeeMatricule;
    private UUID ladderId;
    private String ladderName;
    private UUID currentStepId;
    private String currentStepName;
    private Integer currentStepOrder;
    private LocalDate startDate;
    private BigDecimal adequacyScore;
    private BigDecimal tripleScore;
    private Boolean promotionEligible;
    private Integer gapsCount;
    private LocalDate lastEvaluationDate;
    private Map<String, Object> competencyGaps;
    private LadderStepDTO nextStep;
}
