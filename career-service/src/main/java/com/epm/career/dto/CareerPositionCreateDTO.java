package com.epm.career.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerPositionCreateDTO {
    @NotNull
    private UUID employeeId;

    @NotNull
    private UUID ladderId;

    @NotNull
    private UUID stepId;

    @NotNull
    private LocalDate startDate;
}
