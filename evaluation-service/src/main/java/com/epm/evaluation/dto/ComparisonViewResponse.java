package com.epm.evaluation.dto;

import lombok.*;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ComparisonViewResponse {
    private UUID evaluationId;
    private String evaluationCode;
    private String employeeName;
    private String ladderStepName;
    private List<CompetencyComparison> comparisons;
    private int totalCompetencies;
    private int competenciesWithGap;
    private int significantGaps;
    private double averageGap;
    private RadarChartData radarChart;
}
