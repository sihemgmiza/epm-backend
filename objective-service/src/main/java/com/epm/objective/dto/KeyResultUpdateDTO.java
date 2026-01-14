package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeyResultUpdateDTO {
    private UUID id;
    private UUID keyResultId;
    private BigDecimal previousValue;
    private BigDecimal newValue;
    private UUID updatedBy;
    private String updatedByName;
    private String comment;
    private String evidenceUrl;
    private LocalDate updateDate;
    private LocalDateTime createdAt;
}
