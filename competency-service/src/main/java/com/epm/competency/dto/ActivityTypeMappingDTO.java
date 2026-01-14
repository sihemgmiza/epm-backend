package com.epm.competency.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ActivityTypeMappingDTO {
    private UUID id;
    private String activityType;
    private UUID competencyId;
    private String competencyName;
    private Integer weight;
    private boolean isActive;
}
