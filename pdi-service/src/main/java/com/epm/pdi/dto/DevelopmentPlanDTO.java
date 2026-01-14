package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DevelopmentPlanDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String title;
    private String description;
    private Integer year;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String planType;
    private UUID managerId;
    private String managerName;
    private UUID hrPartnerId;
    private LocalDateTime submittedAt;
    private UUID validatedBy;
    private LocalDateTime validatedAt;
    private String validationComment;
    private BigDecimal totalBudget;
    private BigDecimal spentBudget;
    private String budgetCurrency;
    private Integer overallProgress;
    private Integer actionsTotal;
    private Integer actionsCompleted;
    private UUID interviewId;
    private UUID careerPositionId;
    private List<DevelopmentActionDTO> actions;
    private List<DevelopmentObjectiveDTO> objectives;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
