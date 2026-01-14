package com.epm.pdi.dto;

import lombok.*;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyGapDTO {
    private UUID competencyId;
    private String competencyName;
    private Integer currentLevel;
    private Integer targetLevel;
    private Integer gap;
    private List<TrainingDTO> recommendedTrainings;
}
