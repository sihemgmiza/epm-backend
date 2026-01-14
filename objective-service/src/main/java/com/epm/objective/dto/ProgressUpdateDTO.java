package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressUpdateDTO {
    private BigDecimal currentValue;
    private Integer progressPercentage;
    private String progressType;
    private String comment;
    private UUID updatedBy;
    private String evidenceUrl;
    private Map<String, Object> attachments;
}
