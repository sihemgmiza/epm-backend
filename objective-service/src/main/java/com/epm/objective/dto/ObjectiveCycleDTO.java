package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveCycleDTO {
    private UUID id;
    private String name;
    private String description;
    private Integer year;
    private String period;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate definitionStartDate;
    private LocalDate definitionEndDate;
    private LocalDate midtermReviewDate;
    private LocalDate finalReviewDate;
    private String status;
    private UUID organizationId;
    private UUID departmentId;
    private Integer minObjectives;
    private Integer maxObjectives;
    private Integer weightTotalRequired;
    private Boolean allowCascade;
    private Boolean requireSmartValidation;
    private Map<String, Object> settings;
    private CycleStatistics statistics;
    private Integer objectiveCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
