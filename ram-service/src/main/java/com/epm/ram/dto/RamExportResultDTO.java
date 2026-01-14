package com.epm.ram.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RamExportResultDTO {
    private UUID exportId;
    private String fileName;
    private String format;
    private String downloadUrl;
    private LocalDateTime generatedAt;
    private Long fileSizeBytes;
}
