package com.epm.evaluation.dto;

import com.epm.evaluation.enums.EvaluationStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EvaluationResponse {
    private UUID id;
    private String evaluationCode;
    private UUID employeeId;
    private String employeeName;
    private UUID managerId;
    private String managerName;
    private UUID ladderId;
    private String ladderName;
    private UUID ladderStepId;
    private String ladderStepName;
    private UUID departmentId;
    private EvaluationStatus status;
    private LocalDateTime initiatedAt;
    private LocalDateTime selfEvalDeadline;
    private LocalDateTime selfEvalSubmittedAt;
    private LocalDateTime mgrEvalDeadline;
    private LocalDateTime mgrEvalSubmittedAt;
    private LocalDateTime validatedAt;
    private boolean hasSignificantGap;
    private Integer maxGap;
    private Integer competenciesWithGapCount;
    private String selfEvalComment;
    private String mgrEvalComment;
    private String consolidationComment;
    private List<EvaluationDetailResponse> details;
    private List<AlertResponse> alerts;
    private boolean selfEvalOverdue;
    private boolean mgrEvalOverdue;
}
