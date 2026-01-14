package com.epm.promotion.dto;

import com.epm.promotion.enums.PromotionStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PromotionResponse {
    private UUID id;
    private String promotionCode;
    private UUID employeeId;
    private String employeeName;
    private UUID ladderId;
    private String ladderName;
    private UUID sourceStepId;
    private String sourceStepName;
    private Integer sourceStepOrder;
    private UUID targetStepId;
    private String targetStepName;
    private Integer targetStepOrder;
    private int stepGap;
    private UUID evaluationId;
    private UUID proposedBy;
    private String proposedByName;
    private LocalDateTime proposedAt;
    private PromotionStatus status;
    private Integer gapCount;
    private BigDecimal adequacyScore;
    private Integer totalCompetencies;
    private Integer competenciesMet;
    private boolean promotionAllowed;
    private String blockReason;
    private String validationComment;
    private LocalDateTime validatedAt;
    private LocalDateTime targetCompletionDate;
    private LocalDateTime completedAt;
    private double objectivesProgress;
    private List<GapDetailResponse> gapDetails;
    private List<ObjectiveResponse> objectives;
}
