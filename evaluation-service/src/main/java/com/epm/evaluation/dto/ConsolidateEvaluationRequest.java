package com.epm.evaluation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ConsolidateEvaluationRequest {
    @NotNull(message = "Final levels are required")
    private List<FinalLevel> finalLevels;

    private String comment;
}
