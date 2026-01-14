package com.epm.mobility.dto;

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
public class CompetencyMatchDetailDTO {
    private UUID competencyId;
    private String competencyName;
    private Integer requiredLevel;
    private Integer employeeLevel;
    private Integer gap;
    private BigDecimal matchPercentage;
    private Boolean mandatory;
    private String matchStatus;
}
