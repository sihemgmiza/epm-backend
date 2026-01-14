package com.epm.profile.dto;

import lombok.*;

import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProfileSearchCriteria {
    private UUID departmentId;
    private List<UUID> competencyIds;
    private Integer minSkillCount;
    private Integer minAvgLevel;
    private Boolean hasCertifications;
    private Boolean hasBadges;
    private Integer page;
    private Integer size;
}
