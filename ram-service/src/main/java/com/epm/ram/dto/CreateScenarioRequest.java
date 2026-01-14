package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateScenarioRequest {
    @NotNull(message = "RAM Matrix ID is required")
    private UUID ramMatrixId;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Scenario type is required")
    private String scenarioType;

    private Map<String, Object> parameters;
    private Integer probabilityPercentage;
    private String notes;
}
