package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveProgressDTO {
    private UUID id;
    private UUID objectiveId;
    private LocalDate progressDate;
    private BigDecimal previousValue;
    private BigDecimal currentValue;
    private Integer previousPercentage;
    private Integer currentPercentage;
    private String progressType;
    private String comment;
    private UUID updatedBy;
    private String updatedByName;
    private String evidenceUrl;
    private Map<String, Object> attachments;
    private LocalDateTime createdAt;
}
