package com.epm.competency.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTagMappingRequest {
    @NotNull
    private Long odooTagId;

    @NotBlank
    private String odooTagName;

    @NotNull
    private UUID competencyId;

    private BigDecimal confidenceScore;
    private Boolean isAutoMapped;
}
