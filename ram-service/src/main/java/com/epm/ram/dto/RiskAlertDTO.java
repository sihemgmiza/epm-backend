package com.epm.ram.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RiskAlertDTO {
    private UUID id;
    private String alertCode;
    private UUID matrixId;
    private UUID ramMatrixId;
    private UUID riskId;
    private UUID competencyRiskId;
    private String competencyCode;
    private String competencyName;
    private String title;
    private String description;
    private String alertType;
    private java.math.BigDecimal riskScoreAtTrigger;
    private String riskLevelAtTrigger;
    private String priority;
    private String status;
    private String triggerCondition;
    private Integer thresholdValue;
    private Integer currentValue;
    private LocalDateTime triggeredAt;
    private LocalDateTime acknowledgedAt;
    private UUID acknowledgedBy;
    private String acknowledgedByName;
    private LocalDateTime resolvedAt;
    private UUID resolvedBy;
    private String resolvedByName;
    private String resolutionNotes;
    private Integer escalationLevel;
    private LocalDateTime escalatedAt;
    private UUID escalatedTo;
    private String escalatedToName;
    private LocalDate dueDate;
    private UUID assignedTo;
    private String assignedToName;
    private LocalDateTime assignedAt;
    private List<UUID> notificationRecipients;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private Integer daysOpen;
    private Boolean isOverdue;
}
