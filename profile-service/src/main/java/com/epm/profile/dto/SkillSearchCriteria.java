package com.epm.profile.dto;

import lombok.*;

import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SkillSearchCriteria {
    private UUID employeeId;
    private UUID competencyId;
    private UUID categoryId;
    private UUID domainId;
    private Integer minLevel;
    private Integer maxLevel;
    private Boolean isValidated;
    private Boolean isKeySkill;
    private Boolean hasGap;
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortDir;
}
