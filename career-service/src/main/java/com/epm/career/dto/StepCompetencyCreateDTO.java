package com.epm.career.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
public class StepCompetencyCreateDTO {
    @NotNull
    private UUID competencyId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer requiredLevel;

    private Boolean isMandatory;
    private BigDecimal weight;
}
