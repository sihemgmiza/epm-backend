package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EmployeePdiSummaryDTO {
    private UUID employeeId;
    private String employeeName;
    private String planStatus;
    private Integer progress;
    private Integer actionsTotal;
    private Integer actionsCompleted;
    private BigDecimal budgetAllocated;
    private BigDecimal budgetSpent;
}
