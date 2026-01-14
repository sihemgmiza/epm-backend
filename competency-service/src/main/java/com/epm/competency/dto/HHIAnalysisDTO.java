package com.epm.competency.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HHIAnalysisDTO {
    private UUID competencyId;
    private String competencyName;
    private BigDecimal hhiIndex;
    private String riskLevel;
    private Integer holderCount;
    private BigDecimal totalHours;
    private List<HHIContributorDTO> topContributors;
    private LocalDate analysisDate;
}
