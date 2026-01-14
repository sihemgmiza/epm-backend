package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskScenarioDTO {
    private UUID id;
    private String scenarioCode;
    private UUID matrixId;
    private UUID ramMatrixId;
    private String name;
    private String description;
    private String scenarioType;
    private Map<String, Object> parameters;
    private Map<String, Object> impactAnalysis;
    private List<UUID> affectedCompetencies;
    private Integer affectedCompetenciesCount;
    private BigDecimal overallImpactScore;
    private Integer probabilityPercentage;
    private LocalDateTime simulatedAt;
    private UUID simulatedBy;
    private String simulatedByName;
    private Boolean isBaseline;
    private String notes;
    private LocalDateTime createdAt;
    private List<ScenarioCompetencyImpactDTO> competencyImpacts;
}
