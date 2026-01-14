package com.epm.promotion.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProposePromotionRequest {
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotNull(message = "Target step ID is required")
    private UUID targetStepId;

    private UUID evaluationId;

    private String comment;
}
