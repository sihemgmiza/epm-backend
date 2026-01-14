package com.epm.evaluation.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EvaluationDetailResponse {
    private UUID id;
    private UUID competencyId;
    private String competencyName;
    private String competencyCategory;
    private boolean mandatory;
    private Integer expectedLevel;
    private Integer currentOfficialLevel;
    private Integer selfLevel;
    private String selfComment;
    private Integer managerLevel;
    private String managerComment;
    private Integer finalLevel;
    private String finalComment;
    private Integer gap;
    private Integer gapVsExpected;
    private boolean requiresDevelopment;
    private boolean hasSignificantGap;
}
