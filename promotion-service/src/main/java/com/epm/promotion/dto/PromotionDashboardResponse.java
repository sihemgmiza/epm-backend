package com.epm.promotion.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PromotionDashboardResponse {
    private long totalProposed;
    private long totalValidated;
    private long totalInProgress;
    private long totalCompleted;
    private long totalBlocked;
    private List<PromotionSummary> recentPromotions;
    private List<PromotionsByDepartment> byDepartment;
    private List<PromotionsByLadder> byLadder;
    private double averageCompletionDays;
}
