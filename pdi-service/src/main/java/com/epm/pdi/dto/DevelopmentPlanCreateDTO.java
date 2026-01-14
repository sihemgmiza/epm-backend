package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DevelopmentPlanCreateDTO {
    private UUID employeeId;
    private String title;
    private String description;
    private Integer year;
    private LocalDate startDate;
    private LocalDate endDate;
    private String planType;
    private UUID managerId;
    private UUID hrPartnerId;
    private BigDecimal totalBudget;
    private String budgetCurrency;
    private UUID interviewId;
    private UUID careerPositionId;
    private List<DevelopmentActionCreateDTO> actions;
    private List<DevelopmentObjectiveCreateDTO> objectives;
    private Map<String, Object> metadata;
}
