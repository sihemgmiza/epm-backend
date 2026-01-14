package com.epm.workflow.dto;

import com.epm.workflow.enums.WorkflowAction;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WorkflowActionRequest {
    @NotNull(message = "Action is required")
    private WorkflowAction action;

    private String comment;

    private Map<String, Object> additionalData;
}
