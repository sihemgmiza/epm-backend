package com.epm.analytics.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AlertItem {
    private String alertType;
    private String severity;
    private String message;
    private UUID entityId;
    private String entityType;
    private LocalDateTime createdAt;
}
