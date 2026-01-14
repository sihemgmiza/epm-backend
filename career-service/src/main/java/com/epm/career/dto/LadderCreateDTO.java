package com.epm.career.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LadderCreateDTO {
    @NotNull(message = "Filière ID is required")
    private UUID filiereId;

    @NotBlank(message = "Code is required")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Name is required")
    @Size(max = 200)
    private String name;

    private String description;
    private Integer minExperienceYears;
    private Integer maxExperienceYears;
    private Integer displayOrder;
}
