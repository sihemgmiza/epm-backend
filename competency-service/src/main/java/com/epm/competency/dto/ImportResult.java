package com.epm.competency.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class ImportResult {
    private UUID batchId;
    private int totalProcessed = 0;
    private int imported = 0;
    private int skipped = 0;
    private int deduplicated = 0;
    private int errors = 0;
    private List<ImportError> errorDetails = new ArrayList<>();
    private List<SkipReason> skipReasons = new ArrayList<>();
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public ImportResult(UUID batchId) {
        this.batchId = batchId;
        this.startedAt = LocalDateTime.now();
    }

    public void incrementProcessed() { totalProcessed++; }
    public void incrementImported() { imported++; }
    public void incrementSkipped() { skipped++; }
    public void incrementDeduplicated() { deduplicated++; skipped++; }

    public void addError(int row, String message) {
        errors++;
        errorDetails.add(new ImportError(row, message));
    }

    public void addSkipReason(int row, String reason) {
        skipReasons.add(new SkipReason(row, reason));
    }

    public boolean hasErrors() {
        return !errorDetails.isEmpty();
    }

    public int getErrors() { return errors; }
}
