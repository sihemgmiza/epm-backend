package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecordProgressRequest {
    private BigDecimal currentValue;
    private Integer currentPercentage;
    private String progressType;
    private String comment;
    private String evidenceUrl;
    private Map<String, Object> attachments;
}
