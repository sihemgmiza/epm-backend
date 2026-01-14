package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDTO {
    private UUID id;
    private String applicationCode;
    private UUID postingId;
    private String postingTitle;
    private UUID employeeId;
    private String employeeName;
    private String status;
    private String motivationLetter;
    private String resumeUrl;
    private Integer matchScore;
    private Integer competencyMatchScore;
    private Integer experienceMatchScore;
    private LocalDateTime interviewDate;
    private String interviewResult;
    private String interviewFeedback;
    private LocalDateTime offerSentDate;
    private Boolean offerAccepted;
    private LocalDate startDate;
    private String rejectionReason;
    private List<CompetencyMatchDTO> competencyMatches;
    private LocalDateTime submissionDate;
    private String managerApprovalStatus;
    private String managerComment;
    private UUID managerApproverId;
    private LocalDateTime managerApprovalDate;
    private String withdrawalReason;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
    private List<ApplicationHistoryDTO> history;
}
