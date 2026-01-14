package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DevelopmentActionCreateDTO {
    private String title;
    private String description;
    private String actionType;
    private String priority;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private Integer weight;
    private BigDecimal estimatedCost;
    private UUID trainingId;
    private String trainingProvider;
    private Integer trainingDurationHours;
    private UUID competencyId;
    private Integer targetLevel;
    private Integer currentLevel;
    private Boolean requiresValidation;
    private Map<String, Object> resources;
}
