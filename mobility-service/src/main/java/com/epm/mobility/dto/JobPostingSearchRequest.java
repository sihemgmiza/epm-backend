package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPostingSearchRequest {
    private String keyword;
    private UUID departmentId;
    private UUID locationId;
    private String postingType;
    private String employmentType;
    private List<UUID> competencyIds;
    private Boolean isRemote;
    private Boolean remoteOnly;
    private LocalDate closingDateAfter;
}
