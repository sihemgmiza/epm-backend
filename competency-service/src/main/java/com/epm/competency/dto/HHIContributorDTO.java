package com.epm.competency.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HHIContributorDTO {
    private UUID employeeId;
    private String employeeName;
    private BigDecimal hours;
    private BigDecimal sharePercent;
}
