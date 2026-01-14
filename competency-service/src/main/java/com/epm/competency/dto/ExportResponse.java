package com.epm.competency.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ExportResponse {
    private UUID exportId;
    private String filename;
    private String downloadUrl;
    private String status;
    private LocalDateTime generatedAt;
}
