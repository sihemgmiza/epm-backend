package com.epm.talent.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KeyPersonScoreDTO {
    private UUID employeeId;
    private BigDecimal criticalityScore;
    private BigDecimal rarityScore;
    private BigDecimal impactScore;
    private BigDecimal riskScore;
    private BigDecimal globalScore;
    private Map<String, Object> criteriaDetails;
}
