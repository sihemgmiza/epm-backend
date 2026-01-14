package com.epm.competency.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencyLevelDTO {
    private UUID id;
    private Integer level;
    private String name;
    private String description;
    private List<String> observableBehaviors;
    private List<String> evaluationCriteria;
}
