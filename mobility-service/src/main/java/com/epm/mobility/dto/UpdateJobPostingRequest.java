package com.epm.mobility.dto;

import com.epm.mobility.entity.EmploymentType;
import com.epm.mobility.entity.PostingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateJobPostingRequest {
    private String title;
    private String description;
    private String responsibilities;
    private String qualifications;
    private UUID departmentId;
    private UUID locationId;
    private UUID hiringManagerId;
    private UUID targetPositionId;
    private PostingType postingType;
    private EmploymentType employmentType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private Boolean salaryVisible;
    private LocalDate publicationDate;
    private LocalDate closingDate;
    private Integer positionsAvailable;
    private Boolean remoteEligible;
    private String remoteDetails;

    // Additional fields expected by service
    private BigDecimal salaryRangeMin;
    private BigDecimal salaryRangeMax;
    private Integer remotePercentage;
}
