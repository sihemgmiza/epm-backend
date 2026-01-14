package com.epm.career.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LadderStepCreateDTO {
    @NotNull(message = "Ladder ID is required")
    private UUID ladderId;

    @NotBlank(message = "Name is required")
    @Size(max = 200)
    private String name;

    private String description;

    @NotNull(message = "Step order is required")
    @Min(1)
    private Integer stepOrder;

    private Integer minDurationMonths;
    private BigDecimal salaryRangeMin;
    private BigDecimal salaryRangeMax;
    private Boolean isEntryPoint;
    private Boolean isTerminal;
    private List<StepCompetencyCreateDTO> requiredCompetencies;
}
