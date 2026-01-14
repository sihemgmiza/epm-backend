package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MitigationPlanDTO {
    private UUID id;
    private String planCode;
    private UUID riskId;
    private UUID competencyRiskId;
    private String competencyCode;
    private String competencyName;
    private String title;
    private String description;
    private String objective;
    private String status;
    private Integer targetRiskReduction;
    private Integer actualRiskReduction;
    private LocalDate startDate;
    private LocalDate targetEndDate;
    private LocalDate actualEndDate;
    private Integer progressPercentage;
    private UUID ownerId;
    private String ownerName;
    private BigDecimal budget;
    private String currency;
    private BigDecimal actualCost;
    private List<UUID> linkedPdiIds;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer actionsCount;
    private Integer completedActionsCount;
    private List<MitigationActionDTO> actions;
    private Boolean isOnTrack;
    private Integer daysRemaining;
}
