package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DevelopmentActionDTO {
    private UUID id;
    private UUID planId;
    private String title;
    private String description;
    private String actionType;
    private String status;
    private String priority;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private Integer progress;
    private Integer weight;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
    private UUID trainingId;
    private String trainingTitle;
    private String trainingProvider;
    private Integer trainingDurationHours;
    private UUID competencyId;
    private String competencyName;
    private Integer targetLevel;
    private Integer currentLevel;
    private Boolean requiresValidation;
    private UUID validatedBy;
    private LocalDateTime validatedAt;
    private String evidenceUrl;
    private Boolean certificationObtained;
    private String certificationName;
    private LocalDate certificationDate;
    private Integer progressHistoryCount;
    private Map<String, Object> resources;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
