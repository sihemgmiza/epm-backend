package com.epm.ram.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRiskScenarioRequest {
    private UUID ramMatrixId;
    private String scenarioCode;
    private String name;
    private String description;
    private String scenarioType;
    private Map<String, Object> parameters;
    private Integer probabilityPercentage;
    private Boolean isBaseline;
    private String notes;
}
