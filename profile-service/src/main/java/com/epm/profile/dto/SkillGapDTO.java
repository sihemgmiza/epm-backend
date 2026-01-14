package com.epm.profile.dto;

import lombok.*;

import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SkillGapDTO {
    private UUID competencyId;
    private String competencyCode;
    private String competencyName;
    private String categoryName;
    private Integer declaredLevel;
    private Integer requiredLevel;
    private Integer validatedLevel;
    private Integer gap;
    private String gapType;
    private String recommendation;
}
