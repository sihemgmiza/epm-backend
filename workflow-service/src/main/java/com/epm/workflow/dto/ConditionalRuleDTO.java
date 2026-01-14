package com.epm.workflow.dto;

import lombok.*;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ConditionalRuleDTO {
    private int priority;
    private String ruleCode;
    private String ruleName;
    private String conditionType;
    private String operator;
    private Object conditionValue;
    private String action;
    private Map<String, Object> actionParams;
    private boolean active;
}
