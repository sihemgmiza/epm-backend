package com.epm.profile.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PracticeScoreSummaryDTO {
    private UUID employeeId;
    private String employeeName;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal totalPracticeHours;
    private BigDecimal avgPracticeScore;
    private BigDecimal avgCorrelation;
    private Integer competenciesPracticed;
    private List<PracticeScoreDTO> topPracticed;
    private List<SkillCorrelationDTO> correlationAlerts;
}
