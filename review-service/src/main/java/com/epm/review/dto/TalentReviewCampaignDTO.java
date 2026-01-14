package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalentReviewCampaignDTO {
    private UUID id;
    private String campaignCode;
    private String name;
    private String description;
    private Integer year;
    private String periodType;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate assessmentStartDate;
    private LocalDate assessmentEndDate;
    private LocalDate calibrationStartDate;
    private LocalDate calibrationEndDate;
    private String status;
    private UUID organizationId;
    private List<UUID> includedDepartments;
    private Integer minTenureMonths;
    private Boolean includeManagers;
    private Boolean includeNonManagers;
    private Integer totalEmployees;
    private Integer assessmentsCompleted;
    private Integer assessmentsPending;
    private Integer calibrationSessionsCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
