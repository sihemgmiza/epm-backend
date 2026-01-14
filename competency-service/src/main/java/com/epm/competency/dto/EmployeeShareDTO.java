package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EmployeeShareDTO {
    private UUID employeeId;
    private String employeeName;
    private BigDecimal hours;
    private BigDecimal sharePercent;
}
