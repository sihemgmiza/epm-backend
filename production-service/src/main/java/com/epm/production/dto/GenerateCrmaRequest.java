package com.epm.production.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.UUID;

/**
 * Alias for GenerateCRMARequest with lowercase naming convention
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GenerateCrmaRequest {
    @NotNull(message = "Year is required")
    @Min(value = 2020, message = "Year must be 2020 or later")
    private Integer year;

    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private Integer month;

    private String scope;  // SITE, DEPARTMENT, TEAM
    private UUID scopeId;
    private Boolean includeDetails;

    public boolean isIncludeDetails() {
        return includeDetails != null && includeDetails;
    }
}
