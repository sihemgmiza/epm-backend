package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CompetencyRiskDTO {
    private UUID id;
    private UUID matrixId;
    private UUID ramMatrixId;
    private UUID competencyId;
    private String competencyCode;
    private String competencyName;
    private Integer criticalityScore;
    private Integer rarityScore;
    private Integer impactScore;
    private Integer replacementScore;
    private Integer trendScore;
    private BigDecimal overallRiskScore;
    private String riskLevel;
    private String trendDirection;
    private BigDecimal hhiIndex;
    private Integer keyPersonsCount;
    private Integer holdersCount;
    private String criticalityJustification;
    private String impactJustification;
    private String replacementJustification;
    private String notes;
    private LocalDateTime lastAssessedAt;
    private UUID assessedBy;
    private String assessedByName;
    private LocalDate nextReviewDate;
    private Boolean isCriticalCompetency;
    private List<UUID> keyPersonIds;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer activeMitigationPlans;
    private List<MitigationPlanSummaryDTO> mitigationPlans;
    private List<KeyPersonRiskLinkDTO> keyPersonLinks;
}
