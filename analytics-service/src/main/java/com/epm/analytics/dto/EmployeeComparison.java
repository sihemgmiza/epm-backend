package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EmployeeComparison {
    private UUID employeeId;
    private String employeeName;
    private String department;
    private BigDecimal averageLevel;
    private BigDecimal progress;
    private Map<UUID, Integer> competencyLevels;
}
