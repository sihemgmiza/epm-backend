package com.epm.profile.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SkillEvaluationDTO {
    private UUID id;
    private UUID employeeSkillId;
    private UUID evaluatorId;
    private String evaluatorName;
    private String evaluationType;
    private Integer evaluatedLevel;
    private LocalDate evaluationDate;
    private String comment;
    private Map<String, Object> criteria;
    private Boolean isFinal;
    private LocalDateTime createdAt;
}
