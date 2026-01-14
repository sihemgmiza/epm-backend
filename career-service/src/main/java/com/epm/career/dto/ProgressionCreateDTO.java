package com.epm.career.dto;

import jakarta.validation.constraints.NotBlank;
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
public class ProgressionCreateDTO {
    @NotNull
    private UUID employeeId;

    @NotNull
    private UUID toStepId;

    @NotNull
    private LocalDate progressionDate;

    @NotBlank
    private String progressionType;

    private String justification;
}
