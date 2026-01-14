package com.epm.competency.dto;

import lombok.*;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ImportResponse {
    private UUID batchId;
    private String status;
    private int totalProcessed;
    private int imported;
    private int skipped;
    private int deduplicated;
    private int errors;
    private List<ImportError> errorDetails;
    private String message;

    public static ImportResponse from(ImportResult result) {
        return ImportResponse.builder()
                .batchId(result.getBatchId())
                .status(result.getErrors() > 0 ? "COMPLETED_WITH_ERRORS" : "SUCCESS")
                .totalProcessed(result.getTotalProcessed())
                .imported(result.getImported())
                .skipped(result.getSkipped())
                .deduplicated(result.getDeduplicated())
                .errors(result.getErrors())
                .errorDetails(result.getErrorDetails())
                .message(String.format("Import terminé: %d importées, %d ignorées, %d erreurs",
                        result.getImported(), result.getSkipped(), result.getErrors()))
                .build();
    }
}
