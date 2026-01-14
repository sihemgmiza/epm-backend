package com.epm.mobility.dto;

import com.epm.mobility.entity.EmploymentType;
import com.epm.mobility.entity.PostingStatus;
import com.epm.mobility.entity.PostingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPostingSearchCriteria {
    private String keyword;
    private UUID departmentId;
    private UUID locationId;
    private PostingType postingType;
    private EmploymentType employmentType;
    private Boolean remoteEligible;
    private PostingStatus status;
    private LocalDate publicationDateFrom;
    private LocalDate publicationDateTo;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private List<UUID> requiredCompetencyIds;
}
