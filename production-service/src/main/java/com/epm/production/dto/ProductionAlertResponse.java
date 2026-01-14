package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductionAlertResponse {
    private UUID id;
    private String alertType;
    private String severity;
    private String message;
    private String period;
    private String scope;
    private BigDecimal actualValue;
    private BigDecimal thresholdValue;
    private LocalDateTime triggeredAt;
    private boolean acknowledged;
}
