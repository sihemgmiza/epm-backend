package com.epm.workflow.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StepDefinitionDTO {
    private int level;
    private String stepName;
    private String validatorRole;
    private boolean optional;
    private String skipCondition;
    private int deadlineDays;
    private List<String> allowedActions;
}
