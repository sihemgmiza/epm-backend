package com.epm.analytics.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AtRiskEmployee {
    private UUID employeeId;
    private String employeeName;
    private String department;
    private BigDecimal riskScore;
    private List<String> riskFactors;
    private String suggestedAction;
}
