package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateMitigationPlanRequest {
    @NotNull(message = "Competency Risk ID is required")
    private UUID competencyRiskId;

    private String planCode;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;
    private String objective;

    @Min(1) @Max(100)
    private Integer targetRiskReduction;

    private LocalDate startDate;
    private LocalDate targetEndDate;
    private UUID ownerId;
    private BigDecimal budget;
    private String currency;
    private List<UUID> linkedPdiIds;
    private Map<String, Object> metadata;
}
