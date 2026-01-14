package com.epm.analytics.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReportResponse {
    private UUID reportId;
    private String reportType;
    private String status;
    private String downloadUrl;
    private LocalDateTime generatedAt;
    private LocalDateTime expiresAt;
}
