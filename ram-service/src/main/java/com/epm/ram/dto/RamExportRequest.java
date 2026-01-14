package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RamExportRequest {
    @NotNull(message = "RAM Matrix ID is required")
    private UUID ramMatrixId;

    @NotBlank(message = "Export format is required")
    private String format;

    private Boolean includeHistory;
    private Boolean includeMitigationPlans;
    private Boolean includeKeyPersons;
    private LocalDate fromDate;
    private LocalDate toDate;
}
