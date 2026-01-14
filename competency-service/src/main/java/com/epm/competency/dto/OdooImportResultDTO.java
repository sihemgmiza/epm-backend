package com.epm.competency.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OdooImportResultDTO {
    private UUID batchId;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Integer totalRecords;
    private Integer processedRecords;
    private Integer successCount;
    private Integer errorCount;
    private List<String> errors;
}
