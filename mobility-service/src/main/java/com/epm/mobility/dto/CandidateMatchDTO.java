package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateMatchDTO {
    private UUID employeeId;
    private String employeeName;
    private String department;
    private String jobTitle;
    private Integer matchScore;
    private Double overallScore;
    private Double competencyScore;
    private ApplicationDTO application;
    private Integer competencyMatchPercent;
    private Integer experienceMatchPercent;
    private List<CompetencyMatchDetailDTO> competencyDetails;
    private String recommendation;
}
