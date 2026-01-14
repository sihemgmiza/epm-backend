package com.epm.evaluation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SubmitManagerEvalRequest {
    @NotNull(message = "Skill evaluations are required")
    private List<SkillEvaluation> evaluations;

    private String comment;
}
