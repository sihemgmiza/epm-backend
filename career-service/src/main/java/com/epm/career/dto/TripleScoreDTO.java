package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripleScoreDTO {
    private UUID employeeId;
    private UUID stepId;
    private BigDecimal adequacyScore;
    private BigDecimal potentialScore;
    private BigDecimal performanceScore;
    private BigDecimal tripleScore;
    private Boolean promotionEligible;
    private Integer gapsCount;
    private List<CompetencyGapDTO> gaps;
}
