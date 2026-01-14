package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateCompetencyRiskRequest {
    @NotNull(message = "RAM Matrix ID is required")
    private UUID ramMatrixId;

    @NotNull(message = "Competency ID is required")
    private UUID competencyId;

    private String competencyCode;
    private String competencyName;

    @Min(1) @Max(100)
    private Integer criticalityScore;

    @Min(1) @Max(100)
    private Integer rarityScore;

    @Min(1) @Max(100)
    private Integer impactScore;

    @Min(1) @Max(100)
    private Integer replacementScore;

    @Min(1) @Max(100)
    private Integer trendScore;

    private String criticalityJustification;
    private String impactJustification;
    private String replacementJustification;
    private String notes;
    private LocalDate nextReviewDate;
    private Boolean isCriticalCompetency;
    private Map<String, Object> metadata;

    private java.math.BigDecimal hhiIndex;
    private Integer keyPersonsCount;
    private Integer holdersCount;
    private List<UUID> keyPersonIds;
    private UUID assessedBy;
}
