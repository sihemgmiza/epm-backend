package com.epm.review.dto;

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
public class ManagerReviewDashboardDTO {
    private UUID managerId;
    private Integer totalDirectReports;
    private Integer pendingAssessments;
    private Integer completedAssessments;
    private List<TalentAssessmentDTO> upcomingDeadlines;
    private NineBoxMatrixDTO teamNineBox;
}
