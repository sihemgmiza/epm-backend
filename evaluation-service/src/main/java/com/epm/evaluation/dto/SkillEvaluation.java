package com.epm.evaluation.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SkillEvaluation {
    @NotNull(message = "Competency ID is required")
    private UUID competencyId;

    @NotNull(message = "Level is required")
    @Min(value = 1, message = "Level must be between 1 and 5")
    @Max(value = 5, message = "Level must be between 1 and 5")
    private Integer level;

    private String comment;
}
