package com.epm.workflow.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WorkflowDashboardResponse {
    private long totalPending;
    private long totalValidated;
    private long totalReturned;
    private long totalRejected;
    private long overdueCount;
    private Double averageCompletionDays;
    private List<StatusCount> statusBreakdown;
    private List<WorkflowResponse> recentWorkflows;
    private List<WorkflowResponse> overdueWorkflows;
}
