package com.epm.competency.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternalActivityDTO {
    private UUID id;
    private String pattern;
    private String activityType;
    private BigDecimal impactCoefficient;
    private String description;
    private Boolean isActive;
}
