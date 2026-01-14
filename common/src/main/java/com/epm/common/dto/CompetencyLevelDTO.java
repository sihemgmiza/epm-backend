package com.epm.common.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyLevelDTO {
    private UUID id;
    private UUID competencyId;

    @Min(1) @Max(5)
    private Integer level;

    @NotBlank
    @Size(max = 50)
    private String label;

    private String description;
    private List<String> observableBehaviors;
    private List<String> evaluationCriteria;
}
