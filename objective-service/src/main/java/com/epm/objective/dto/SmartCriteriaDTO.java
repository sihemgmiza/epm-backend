package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SmartCriteriaDTO {
    private Boolean isSpecific;
    private String specificDetails;
    private Boolean isMeasurable;
    private String measureType;
    private BigDecimal targetValue;
    private String targetUnit;
    private BigDecimal baselineValue;
    private Boolean isAchievable;
    private String achievableJustification;
    private Boolean isRelevant;
    private String relevantAlignment;
    private Boolean isTimeBound;
    private LocalDate dueDate;
}
