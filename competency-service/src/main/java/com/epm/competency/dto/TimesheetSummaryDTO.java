package com.epm.competency.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimesheetSummaryDTO {
    private UUID employeeId;
    private String employeeName;
    private UUID competencyId;
    private String competencyName;
    private BigDecimal totalHours;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Integer entryCount;
}
