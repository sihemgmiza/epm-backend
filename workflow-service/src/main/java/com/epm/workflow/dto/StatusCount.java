package com.epm.workflow.dto;

import com.epm.workflow.enums.WorkflowStatus;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StatusCount {
    private WorkflowStatus status;
    private long count;
}
