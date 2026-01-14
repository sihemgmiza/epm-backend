package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DepartmentStats {
    private UUID departmentId;
    private String departmentName;
    private int headcount;
    private BigDecimal avgSkillLevel;
    private int keyPersonsCount;
    private BigDecimal productivityRate;
}
