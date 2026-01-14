package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DepartmentRiskComparisonDTO {
    private UUID departmentId;
    private String departmentName;
    private BigDecimal averageRiskScore;
    private Integer criticalRisks;
    private Integer totalRisks;
    private String trend;
}
