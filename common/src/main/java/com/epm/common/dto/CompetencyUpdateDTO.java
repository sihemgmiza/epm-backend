package com.epm.common.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyUpdateDTO {
    @Size(max = 200)
    private String name;

    private String description;
    private UUID domainId;
    private Boolean isCritical;
    private Boolean isRare;

    @Min(1) @Max(5)
    private Integer complexityLevel;
}
