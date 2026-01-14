package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveDTO {
    private UUID id;
    private UUID cycleId;
    private String cycleName;
    private UUID employeeId;
    private String employeeName;
    private String title;
    private String description;
    private String type;
    private String category;
    private Boolean isSpecific;
    private String specificDetails;
    private Boolean isMeasurable;
    private String measureType;
    private Boolean isAchievable;
    private String achievableJustification;
    private Boolean isRelevant;
    private String relevantAlignment;
    private Boolean isTimeBound;
    private SmartCriteriaDTO smartCriteria;
    private Integer smartScore;
    private Integer weight;
    private BigDecimal targetValue;
    private String targetUnit;
    private BigDecimal baselineValue;
    private BigDecimal currentValue;
    private Integer progressPercentage;
    private String status;
    private UUID parentObjectiveId;
    private String parentObjectiveTitle;
    private Integer childObjectiveCount;
    private Integer cascadeWeight;
    private Integer cascadeLevel;
    private List<ObjectiveSummaryDTO> childObjectives;
    private List<KeyResultDTO> keyResults;
    private Integer keyResultCount;
    private Integer keyResultsProgress;
    private UUID managerId;
    private String managerName;
    private UUID validatedBy;
    private LocalDateTime validatedAt;
    private String validationComment;
    private String rejectedReason;
    private List<LinkedCompetencyDTO> linkedCompetencies;
    private List<ObjectiveProgressDTO> recentProgress;
    private LocalDate dueDate;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
