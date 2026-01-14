package com.epm.analytics.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReportRequest {
    private String reportType;
    private UUID departmentId;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<String> metrics;
    private String format;
}
