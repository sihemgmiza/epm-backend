package com.epm.promotion.dto;

import com.epm.promotion.enums.PromotionStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PromotionSummary {
    private UUID id;
    private String promotionCode;
    private String employeeName;
    private String ladderName;
    private String sourceStepName;
    private String targetStepName;
    private PromotionStatus status;
    private LocalDateTime proposedAt;
    private double objectivesProgress;
}
