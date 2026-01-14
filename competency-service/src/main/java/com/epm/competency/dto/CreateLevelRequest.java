package com.epm.competency.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateLevelRequest {
    @NotNull @Min(1) @Max(5)
    private Integer level;

    @NotBlank
    private String name;

    private String description;
    private List<String> observableBehaviors;
    private List<String> evaluationCriteria;
}
