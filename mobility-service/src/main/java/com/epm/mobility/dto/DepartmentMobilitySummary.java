package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentMobilitySummary {
    private UUID departmentId;
    private String departmentName;
    private Integer openPostings;
    private Integer applications;
    private Integer positionsFilled;
    private Integer employeesWithWishes;
    private BigDecimal internalMobilityRate;
}
