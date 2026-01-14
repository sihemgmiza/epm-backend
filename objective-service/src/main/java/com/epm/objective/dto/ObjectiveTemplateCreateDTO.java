package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveTemplateCreateDTO {
    private String name;
    private String description;
    private String category;
    private Integer defaultWeight;
    private String suggestedMeasureType;
    private String suggestedTargetUnit;
    private String smartGuidance;
    private UUID departmentId;
    private UUID jobFamilyId;
    private List<Map<String, Object>> keyResultSuggestions;
}
