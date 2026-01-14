package com.epm.user.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditSearchCriteria {
    private String tableName;
    private UUID recordId;
    private String action;
    private UUID changedBy;
    private LocalDateTime fromDate;
    private LocalDateTime toDate;
    private Integer page;
    private Integer size;
}
