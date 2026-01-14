package com.epm.evaluation.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AlertDashboardResponse {
    private long totalAlerts;
    private long newAlerts;
    private long inProgressAlerts;
    private long resolvedAlerts;
    private List<AlertResponse> recentAlerts;
    private List<AlertsByDepartment> alertsByDepartment;
}
