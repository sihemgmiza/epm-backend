package com.epm.evaluation.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyComparison {
    private UUID competencyId;
    private String competencyName;
    private String category;
    private Integer expectedLevel;
    private Integer selfLevel;
    private Integer managerLevel;
    private Integer gap;
    private String gapIndicator;
}
