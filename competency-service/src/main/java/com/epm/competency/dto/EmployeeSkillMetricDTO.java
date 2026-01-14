package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EmployeeSkillMetricDTO {
    private UUID employeeId;
    private String employeeName;
    private UUID competencyId;
    private String competencyName;
    private BigDecimal totalHours12m;
    private BigDecimal totalHours6m;
    private BigDecimal totalHours3m;
    private boolean isPracticed;
    private Integer practiceScore;
    private String trend;
    private LocalDate lastPracticeDate;
}
