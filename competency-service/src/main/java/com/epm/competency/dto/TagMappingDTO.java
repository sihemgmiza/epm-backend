package com.epm.competency.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagMappingDTO {
    private UUID id;
    private Long odooTagId;
    private String odooTagName;
    private UUID competencyId;
    private String competencyName;
    private BigDecimal confidenceScore;
    private Boolean isAutoMapped;
    private Boolean isValidated;
    private LocalDateTime validatedAt;
}
