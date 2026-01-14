package com.epm.promotion.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SuggestedObjective {
    private UUID competencyId;
    private String competencyName;
    private Integer currentLevel;
    private Integer targetLevel;
    private Integer gap;
    private String suggestedTitle;
    private String suggestedDescription;
    private LocalDate suggestedTargetDate;
}
