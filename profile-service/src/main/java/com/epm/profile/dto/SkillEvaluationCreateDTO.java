package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SkillEvaluationCreateDTO {
    @NotNull(message = "Employee skill ID is required")
    private UUID employeeSkillId;

    @NotBlank(message = "Evaluation type is required")
    private String evaluationType;

    @NotNull(message = "Evaluated level is required")
    @Min(1) @Max(5)
    private Integer evaluatedLevel;

    private LocalDate evaluationDate;

    private String comment;

    private Map<String, Object> criteria;

    private Boolean isFinal;
}
