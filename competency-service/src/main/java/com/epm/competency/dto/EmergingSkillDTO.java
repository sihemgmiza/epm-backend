package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EmergingSkillDTO {
    private String tagName;
    private UUID competencyId;
    private String competencyName;
    private int employeeCount;
    private BigDecimal totalHours;
    private BigDecimal growthRate;
    private boolean isMapped;
    private LocalDate firstSeen;
}
