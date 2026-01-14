package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCampaignRequest {
    private String name;
    private String description;
    private LocalDate assessmentStartDate;
    private LocalDate assessmentEndDate;
    private LocalDate calibrationStartDate;
    private LocalDate calibrationEndDate;
    private List<UUID> includedDepartments;
    private List<UUID> excludedEmployees;
}
