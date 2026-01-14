package com.epm.competency.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidateTagMappingRequest {
    @NotNull
    private UUID mappingId;

    private UUID newCompetencyId;
}
