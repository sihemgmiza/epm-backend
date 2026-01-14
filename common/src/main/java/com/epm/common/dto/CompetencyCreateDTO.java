package com.epm.common.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyCreateDTO {
    @NotBlank(message = "Code is required")
    @Size(max = 30)
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Code must be uppercase alphanumeric with _ or -")
    private String code;

    @NotBlank(message = "Name is required")
    @Size(max = 200)
    private String name;

    private String description;

    @NotNull(message = "Domain ID is required")
    private UUID domainId;

    private Boolean isCritical;
    private Boolean isRare;

    @Min(1) @Max(5)
    private Integer complexityLevel;

    private List<CompetencyLevelDTO> levels;
}
