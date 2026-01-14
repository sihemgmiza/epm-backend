package com.epm.evaluation.dto;

import lombok.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EvaluationHistoryResponse {
    private UUID employeeId;
    private String employeeName;
    private List<EvaluationSummary> evaluations;
    private Map<String, List<SkillEvolution>> skillEvolutions;
}
