package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SkillConcentrationDTO {
    private UUID scopeId;
    private String scopeName;
    private UUID competencyId;
    private String competencyName;
    private BigDecimal hhiIndex;
    private String riskLevel;
    private int totalEmployees;
    private int employeesWithSkill;
    private BigDecimal topHolderPercent;
    private List<EmployeeShareDTO> topHolders;
}
