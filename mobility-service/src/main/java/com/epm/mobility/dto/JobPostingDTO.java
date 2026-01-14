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
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPostingDTO {
    private UUID id;
    private String postingCode;
    private String title;
    private String description;
    private String responsibilities;
    private String qualifications;
    private UUID departmentId;
    private String departmentName;
    private UUID locationId;
    private String locationName;
    private UUID hiringManagerId;
    private String hiringManagerName;
    private UUID targetPositionId;
    private String targetPositionTitle;
    private PostingType postingType;
    private EmploymentType employmentType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private Boolean salaryVisible;
    private LocalDate publicationDate;
    private LocalDate closingDate;
    private Integer positionsAvailable;
    private Integer positionsFilled;
    private PostingStatus status;
    private Boolean remoteEligible;
    private String remoteDetails;
    private List<PostingCompetencyDTO> requiredCompetencies;
    private Integer applicationCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
