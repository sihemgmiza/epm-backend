package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuccessionPlanDTO {
    private UUID id;
    private UUID positionId;
    private String positionTitle;
    private UUID incumbentId;
    private String incumbentName;
    private UUID departmentId;
    private String departmentName;
    private String criticality;
    private String riskLevel;
    private String riskFactors;
    private LocalDate expectedVacancyDate;
    private String vacancyReason;
    private String status;
    private String notes;
    private LocalDateTime lastReviewedAt;
    private UUID lastReviewedBy;
    private List<SuccessionCandidateDTO> candidates;
    private Integer candidateCount;
    private Integer readyNowCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
