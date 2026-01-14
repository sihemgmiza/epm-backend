package com.epm.evaluation.dto;

import com.epm.evaluation.entity.EvaluationAlert;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AlertResponse {
    private UUID id;
    private UUID competencyId;
    private String competencyName;
    private Integer selfLevel;
    private Integer managerLevel;
    private Integer gap;
    private EvaluationAlert.AlertStatus status;
    private UUID hrbpId;
    private String hrbpName;
    private LocalDateTime alertedAt;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
    private String resolutionComment;
}
