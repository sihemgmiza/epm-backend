package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateKPITargetsRequest {
    private BigDecimal productivityTarget;
    private BigDecimal occupationTarget;
    private BigDecimal correctionThreshold;
    private BigDecimal yieldTarget;
}
