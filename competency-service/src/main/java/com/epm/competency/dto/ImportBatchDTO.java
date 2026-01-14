package com.epm.competency.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ImportBatchDTO {
    private UUID id;
    private String filename;
    private String status;
    private Integer totalRows;
    private Integer importedRows;
    private Integer skippedRows;
    private Integer errorRows;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private UUID importedBy;
}
