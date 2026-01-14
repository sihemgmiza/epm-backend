package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateKeyResultRequest {
    private String title;
    private String description;
    private String measureType;
    private BigDecimal targetValue;
    private String targetUnit;
    private BigDecimal baselineValue;
    private Integer weight;
    private LocalDate dueDate;
    private Integer sortOrder;
}
