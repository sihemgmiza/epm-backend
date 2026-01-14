package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerSearchCriteria {
    private UUID filiereId;
    private UUID ladderId;
    private UUID stepId;
    private UUID departmentId;
    private Boolean promotionEligible;
    private BigDecimal minAdequacyScore;
    private BigDecimal maxAdequacyScore;
    private Integer minGaps;
    private Integer maxGaps;
    private String searchTerm;
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortDirection;
}
