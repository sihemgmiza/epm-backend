package com.epm.workflow.dto;

import com.epm.workflow.enums.WorkflowStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WorkflowStepResponse {
    private UUID id;
    private Integer level;
    private String stepName;
    private String validatorRole;
    private UUID validatorId;
    private String validatorName;
    private WorkflowStatus status;
    private boolean optional;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String comment;
    private boolean overdue;
}
