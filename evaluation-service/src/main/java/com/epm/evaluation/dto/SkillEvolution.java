package com.epm.evaluation.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SkillEvolution {
    private LocalDateTime date;
    private Integer level;
    private String evaluationCode;
}
