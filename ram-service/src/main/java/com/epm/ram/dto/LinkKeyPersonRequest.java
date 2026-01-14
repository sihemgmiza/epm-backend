package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LinkKeyPersonRequest {
    @NotNull(message = "Competency Risk ID is required")
    private UUID competencyRiskId;

    @NotNull(message = "Key Person ID is required")
    private UUID keyPersonId;

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    private String employeeName;
    private BigDecimal keyPersonScore;
    private Integer competencyLevel;
    private String departureRisk;
    private String notes;
}
