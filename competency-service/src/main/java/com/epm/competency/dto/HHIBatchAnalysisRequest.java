package com.epm.competency.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HHIBatchAnalysisRequest {
    private UUID departmentId;
    private UUID categoryId;
    private UUID domainId;
    private LocalDate fromDate;
    private LocalDate toDate;
}
