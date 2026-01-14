package com.epm.workflow.dto;

import com.epm.workflow.enums.MatrixType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateConfigurationRequest {
    @NotNull(message = "Matrix type is required")
    private MatrixType matrixType;

    @NotBlank(message = "Configuration name is required")
    private String configName;

    private String description;

    @NotNull(message = "Number of levels is required")
    private Integer numberOfLevels;

    @NotNull(message = "Step definitions are required")
    private List<StepDefinitionDTO> stepDefinitions;

    private List<ConditionalRuleDTO> conditionalRules;

    private Integer defaultDeadlineDays;

    private Integer reminderDaysBefore;

    private Integer escalationDays;

    private String scope;

    private UUID departmentId;
}
