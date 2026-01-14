package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TopPracticedSkillDTO {
    private UUID competencyId;
    private String competencyName;
    private String categoryName;
    private BigDecimal totalHours;
    private int employeeCount;
    private BigDecimal avgHoursPerEmployee;
}
