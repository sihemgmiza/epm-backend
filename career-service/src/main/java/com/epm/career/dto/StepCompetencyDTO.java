package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StepCompetencyDTO {
    private UUID id;
    private UUID competencyId;
    private String competencyCode;
    private String competencyName;
    private Integer requiredLevel;
    private Boolean isMandatory;
    private BigDecimal weight;
}
