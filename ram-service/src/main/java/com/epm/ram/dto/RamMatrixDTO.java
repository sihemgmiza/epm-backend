package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RamMatrixDTO {
    private UUID id;
    private String matrixCode;
    private String name;
    private String description;
    private UUID organizationId;
    private UUID departmentId;
    private String departmentName;
    private String status;
    private BigDecimal criticalityWeight;
    private BigDecimal rarityWeight;
    private BigDecimal impactWeight;
    private BigDecimal replacementWeight;
    private BigDecimal trendWeight;
    private Integer criticalThreshold;
    private Integer highThreshold;
    private Integer mediumThreshold;
    private LocalDate effectiveDate;
    private LocalDate reviewDate;
    private UUID ownerId;
    private String ownerName;
    private Boolean isActive;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer totalRisks;
    private Integer risksCount;
    private Integer alertsCount;
    private Integer criticalRisks;
    private Integer highRisks;
    private Integer mediumRisks;
    private Integer lowRisks;
    private List<CompetencyRiskDTO> competencyRisks;
}
