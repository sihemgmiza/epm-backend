package com.epm.competency.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCompetencyRequest {
    @Size(max = 150)
    private String name;

    private String description;
    private UUID domainId;

    @Min(1) @Max(5)
    private Integer maxLevel;

    private Boolean isCritical;
    private Boolean isActive;
}
