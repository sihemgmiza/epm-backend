package com.epm.user.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogDTO {
    private Long id;
    private String tableName;
    private UUID recordId;
    private String action;
    private Map<String, Object> oldValues;
    private Map<String, Object> newValues;
    private UUID changedBy;
    private String changedByUsername;
    private LocalDateTime changedAt;
    private String ipAddress;
}
