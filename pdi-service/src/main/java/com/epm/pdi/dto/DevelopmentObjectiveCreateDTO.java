package com.epm.pdi.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DevelopmentObjectiveCreateDTO {
    private String title;
    private String description;
    private String objectiveType;
    private LocalDate targetDate;
    private UUID competencyId;
    private Integer targetCompetencyLevel;
    private UUID careerStepId;
    private Integer sortOrder;
}
