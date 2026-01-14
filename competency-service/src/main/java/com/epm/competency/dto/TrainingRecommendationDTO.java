package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainingRecommendationDTO {
    private UUID employeeId;
    private String employeeName;
    private UUID competencyId;
    private String competencyName;
    private String reason;
    private BigDecimal practiceHours;
    private Integer currentLevel;
    private Integer suggestedLevel;
    private List<String> suggestedTrainings;
    private List<String> suggestedCertifications;
}
