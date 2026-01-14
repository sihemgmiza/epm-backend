package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyGapDTO {
    private UUID competencyId;
    private String competencyName;
    private Integer requiredLevel;
    private Integer currentLevel;
    private Integer gap;
    private Boolean isMandatory;
}
