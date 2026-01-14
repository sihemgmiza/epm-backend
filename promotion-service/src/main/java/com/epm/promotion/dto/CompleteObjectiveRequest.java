package com.epm.promotion.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompleteObjectiveRequest {
    @NotNull(message = "Achieved level is required")
    private Integer achievedLevel;

    private String comment;
}
