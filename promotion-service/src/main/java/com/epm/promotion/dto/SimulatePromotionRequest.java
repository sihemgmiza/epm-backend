package com.epm.promotion.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SimulatePromotionRequest {
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotNull(message = "Target step ID is required")
    private UUID targetStepId;

    private List<VirtualSkillLevel> virtualLevels;
}
