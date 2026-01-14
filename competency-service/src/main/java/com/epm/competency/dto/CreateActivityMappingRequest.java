package com.epm.competency.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateActivityMappingRequest {
    @NotBlank
    private String pattern;

    @NotBlank
    private String activityType;

    private BigDecimal impactCoefficient;
    private String description;
}
