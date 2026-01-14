package com.epm.pdi.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DevelopmentObjectiveDTO {
    private UUID id;
    private UUID planId;
    private String title;
    private String description;
    private String objectiveType;
    private LocalDate targetDate;
    private Boolean isAchieved;
    private LocalDate achievedDate;
    private UUID competencyId;
    private String competencyName;
    private Integer targetCompetencyLevel;
    private UUID careerStepId;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
