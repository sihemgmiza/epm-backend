package com.epm.workflow.dto;

import com.epm.workflow.enums.WorkflowAction;
import com.epm.workflow.enums.WorkflowStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WorkflowHistoryResponse {
    private UUID id;
    private WorkflowAction action;
    private WorkflowStatus previousStatus;
    private WorkflowStatus newStatus;
    private UUID actorId;
    private String actorName;
    private String actorRole;
    private LocalDateTime actionDate;
    private String comment;
    private Integer validationLevel;
    private boolean delegatedAction;
    private String delegatorName;
    private Map<String, Object> changedFields;
}
