package com.epm.evaluation.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EvaluationSummary {
    private UUID id;
    private String evaluationCode;
    private LocalDateTime validatedAt;
    private String ladderStepName;
    private int competenciesEvaluated;
    private double averageLevel;
}
