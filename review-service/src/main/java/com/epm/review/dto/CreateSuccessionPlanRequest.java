package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSuccessionPlanRequest {
    private UUID positionId;
    private String positionTitle;
    private UUID incumbentId;
    private UUID departmentId;
    private String criticality;
    private String riskLevel;
    private String riskFactors;
    private LocalDate expectedVacancyDate;
    private String vacancyReason;
    private String notes;
}
