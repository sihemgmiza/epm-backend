package com.epm.mobility.dto;

import com.epm.mobility.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobilityApplicationDTO {
    private UUID id;
    private String applicationCode;
    private UUID jobPostingId;
    private String jobPostingTitle;
    private UUID employeeId;
    private String employeeName;
    private String employeeCurrentPosition;
    private UUID currentDepartmentId;
    private String currentDepartmentName;
    private ApplicationStatus status;
    private String motivationLetter;
    private BigDecimal competencyMatchScore;
    private BigDecimal experienceMatchScore;
    private BigDecimal overallScore;
    private ManagerApprovalStatus managerApprovalStatus;
    private UUID managerApprovalBy;
    private String managerApprovalByName;
    private LocalDateTime managerApprovalDate;
    private String managerApprovalComments;
    private Boolean hrReviewCompleted;
    private UUID hrReviewBy;
    private String hrReviewByName;
    private LocalDateTime hrReviewDate;
    private String hrReviewNotes;
    private LocalDateTime interviewDate;
    private String interviewLocation;
    private String interviewNotes;
    private Integer interviewRating;
    private String interviewFeedback;
    private String finalDecision;
    private String finalDecisionReason;
    private UUID finalDecisionBy;
    private LocalDateTime finalDecisionDate;
    private LocalDate offerDate;
    private LocalDate offerExpiryDate;
    private Boolean offerAccepted;
    private LocalDate offerResponseDate;
    private LocalDate proposedStartDate;
    private List<ApplicationCompetencyMatchDTO> competencyMatches;
    private List<ApplicationHistoryDTO> history;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
