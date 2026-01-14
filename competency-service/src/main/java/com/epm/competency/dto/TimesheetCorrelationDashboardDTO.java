package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TimesheetCorrelationDashboardDTO {
    private BigDecimal totalHoursAnalyzed;
    private int totalEmployeesAnalyzed;
    private int practicedSkillsCount;
    private int uniqueCompetencies;
    private int unmappedTagsCount;
    private int highRiskConcentrations;

    private List<TopPracticedSkillDTO> topPracticedSkills;
    private List<EmergingSkillDTO> emergingSkills;
    private List<SkillConcentrationDTO> concentrationRisks;
    private List<EmployeeSkillMetricDTO> recentPractice;

    private ImportStatsDTO importStats;
}
