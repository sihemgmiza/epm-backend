package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerDashboardDTO {
    private Integer totalEmployeesWithPosition;
    private Integer totalLadders;
    private Integer totalSteps;
    private Integer promotionEligibleCount;
    private BigDecimal averageAdequacyScore;
    private Map<String, Integer> employeesByFiliere;
    private Map<String, Integer> employeesByStep;
    private List<ProgressionHistoryDTO> recentProgressions;
}
