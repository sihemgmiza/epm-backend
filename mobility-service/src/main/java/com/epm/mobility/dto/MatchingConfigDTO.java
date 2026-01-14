package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchingConfigDTO {
    private BigDecimal competencyWeight;
    private BigDecimal experienceWeight;
    private BigDecimal educationWeight;
    private BigDecimal performanceWeight;
    private Integer minimumMatchThreshold;
    private Boolean includeDevelopmentPotential;
}
