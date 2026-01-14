package com.epm.profile.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SkillCorrelationDTO {
    private UUID competencyId;
    private String competencyName;
    private Integer declaredLevel;
    private BigDecimal practiceScore;
    private BigDecimal correlation;
    private String alertType;
    private String recommendation;
}
