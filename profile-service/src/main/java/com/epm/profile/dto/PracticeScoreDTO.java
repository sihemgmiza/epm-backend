package com.epm.profile.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PracticeScoreDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private UUID competencyId;
    private String competencyName;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal totalHours;
    private BigDecimal practiceScore;
    private BigDecimal frequencyScore;
    private BigDecimal recencyScore;
    private BigDecimal consistencyScore;
    private BigDecimal correlationDeclared;
    private Integer sourceTimesheetCount;
    private LocalDateTime calculationDate;
}
