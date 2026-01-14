package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CampaignSummary {
    private int totalActive;
    private int interviewsPending;
    private int interviewsCompleted;
    private BigDecimal completionRate;
}
