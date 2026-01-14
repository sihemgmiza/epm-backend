package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DevelopmentPlanUpdateDTO {
    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private UUID managerId;
    private UUID hrPartnerId;
    private BigDecimal totalBudget;
    private String budgetCurrency;
    private Map<String, Object> metadata;
}
