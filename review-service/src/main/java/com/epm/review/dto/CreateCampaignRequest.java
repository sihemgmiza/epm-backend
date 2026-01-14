package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCampaignRequest {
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
    private UUID organizationId;
    private List<UUID> includedDepartments;
    private List<UUID> excludedEmployees;
    private Integer minTenureMonths;
    private Boolean includeManagers;
    private Boolean includeNonManagers;
}
