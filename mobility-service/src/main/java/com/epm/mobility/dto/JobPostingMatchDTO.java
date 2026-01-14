package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPostingMatchDTO {
    private JobPostingDTO posting;
    private Double matchScore;
    private BigDecimal overallMatchScore;
    private BigDecimal competencyMatchScore;
    private BigDecimal experienceMatchScore;
    private List<CompetencyMatchDetailDTO> competencyMatches;
    private List<String> matchingStrengths;
    private List<String> matchingCompetencies;
    private List<String> missingCompetencies;
    private List<String> developmentAreas;
    private Boolean meetsMinimumRequirements;
}
