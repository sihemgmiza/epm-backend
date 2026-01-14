package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AlertMetricsDTO {
    private Integer totalAlerts;
    private Integer resolvedAlerts;
    private Integer pendingAlerts;
    private Integer escalatedAlerts;
    private BigDecimal averageResolutionTimeDays;
    private Map<String, Integer> alertsByPriority;
}
