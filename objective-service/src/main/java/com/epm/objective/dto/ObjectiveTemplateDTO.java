package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveTemplateDTO {
    private UUID id;
    private String name;
    private String description;
    private String category;
    private Integer defaultWeight;
    private String suggestedMeasureType;
    private String suggestedTargetUnit;
    private String smartGuidance;
    private UUID departmentId;
    private UUID jobFamilyId;
    private Boolean isActive;
    private List<Map<String, Object>> keyResultSuggestions;
    private LocalDateTime createdAt;
}
