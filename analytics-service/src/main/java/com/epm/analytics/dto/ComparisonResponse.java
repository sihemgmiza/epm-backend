package com.epm.analytics.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ComparisonResponse {
    private LocalDate startDate;
    private LocalDate endDate;
    private List<EmployeeComparison> employees;
    private List<CompetencyComparison> competencies;
}
