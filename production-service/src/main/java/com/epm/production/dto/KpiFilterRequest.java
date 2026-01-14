package com.epm.production.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KpiFilterRequest {
    private Integer year;
    private Integer month;
    private String scope;
    private UUID scopeId;
    private UUID departmentId;
}
