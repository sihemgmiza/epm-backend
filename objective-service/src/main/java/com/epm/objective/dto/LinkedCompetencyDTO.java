package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LinkedCompetencyDTO {
    private UUID id;
    private UUID competencyId;
    private String competencyName;
    private String competencyCode;
    private Integer expectedLevel;
    private String justification;
}
