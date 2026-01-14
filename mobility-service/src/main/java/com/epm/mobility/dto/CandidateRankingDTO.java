package com.epm.mobility.dto;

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
public class CandidateRankingDTO {
    private UUID applicationId;
    private UUID employeeId;
    private String employeeName;
    private String currentPosition;
    private BigDecimal overallScore;
    private BigDecimal competencyScore;
    private BigDecimal experienceScore;
    private Integer rank;
    private List<String> strengths;
    private List<String> concerns;
    private String recommendation;
}
