package com.epm.mobility.dto;

import com.epm.mobility.entity.ApplicationStatus;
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
public class ApplicationSearchCriteria {
    private UUID jobPostingId;
    private UUID employeeId;
    private UUID departmentId;
    private ApplicationStatus status;
    private ManagerApprovalStatus managerApprovalStatus;
    private LocalDate appliedFrom;
    private LocalDate appliedTo;
    private BigDecimal minMatchScore;
}
