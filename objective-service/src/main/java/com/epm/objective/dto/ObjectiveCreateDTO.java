package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveCreateDTO {
    private UUID cycleId;
    private UUID employeeId;
    private String title;
    private String description;
    private String type;
    private String category;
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
    private Integer weight;
    private UUID parentObjectiveId;
    private Integer cascadeWeight;
    private UUID managerId;
    private List<KeyResultCreateDTO> keyResults;
    private List<UUID> linkedCompetencyIds;
    private java.util.Map<String, Object> metadata;
}
