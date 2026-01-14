package com.epm.competency.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCompetencyRequest {
    @NotBlank(message = "Code is required")
    @Size(max = 20)
    private String code;

    @NotBlank(message = "Name is required")
    @Size(max = 150)
    private String name;

    private String description;

    @NotNull(message = "Domain ID is required")
    private UUID domainId;

    @Min(1) @Max(5)
    private Integer maxLevel = 5;

    private Boolean isCritical = false;

    private List<CreateLevelRequest> levels;
}
