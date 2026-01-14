package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuccessionCandidateDTO {
    private UUID id;
    private UUID planId;
    private UUID candidateId;
    private String candidateName;
    private String currentRole;
    private String department;
    private Integer priority;
    private String readiness;
    private Double readinessScore;
    private Double competencyMatchScore;
    private Double experienceMatchScore;
    private List<Map<String, Object>> competencyGaps;
    private List<String> developmentActions;
    private String strengths;
    private String developmentNeeds;
    private String riskFactors;
    private String interestLevel;
    private String mobilityConstraints;
    private UUID mentorId;
    private String mentorName;
    private String status;
    private LocalDate assessmentDate;
    private String notes;
}
