package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateCompetencyRiskRequest {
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
    private Map<String, Object> metadata;

    private java.math.BigDecimal hhiIndex;
    private Integer keyPersonsCount;
    private Integer holdersCount;
    private List<UUID> keyPersonIds;
    private Boolean isCriticalCompetency;
    private UUID assessedBy;
    private String changeReason;
}
