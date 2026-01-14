package com.epm.workflow.dto;

import com.epm.workflow.enums.MatrixType;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ConfigurationResponse {
    private UUID id;
    private MatrixType matrixType;
    private String configName;
    private String description;
    private Integer configVersion;
    private Integer numberOfLevels;
    private List<StepDefinitionDTO> stepDefinitions;
    private List<ConditionalRuleDTO> conditionalRules;
    private Integer defaultDeadlineDays;
    private Integer reminderDaysBefore;
    private Integer escalationDays;
    private String scope;
    private UUID departmentId;
    private boolean active;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
}
