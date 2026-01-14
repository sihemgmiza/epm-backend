package com.epm.evaluation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class InitiateEvaluationRequest {
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    private UUID ladderStepId;

    private Integer selfEvalDeadlineDays;

    private Integer mgrEvalDeadlineDays;
}
