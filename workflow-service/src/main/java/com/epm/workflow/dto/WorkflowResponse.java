package com.epm.workflow.dto;

import com.epm.workflow.enums.MatrixType;
import com.epm.workflow.enums.WorkflowStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WorkflowResponse {
    private UUID id;
    private String workflowCode;
    private MatrixType matrixType;
    private String entityType;
    private UUID entityId;
    private WorkflowStatus status;
    private Integer currentLevel;
    private Integer maxLevels;
    private UUID initiatedBy;
    private String initiatorName;
    private LocalDateTime initiatedAt;
    private UUID currentValidatorId;
    private String currentValidatorName;
    private UUID departmentId;
    private String departmentName;
    private LocalDateTime deadline;
    private boolean overdue;
    private boolean escalated;
    private LocalDateTime completedAt;
    private List<WorkflowStepResponse> steps;
    private Map<String, Object> metadata;
}
