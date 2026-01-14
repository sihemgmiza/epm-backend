package com.epm.analytics.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ComparisonRequest {
    private List<UUID> employeeIds;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<UUID> competencyIds;
    private String category;
}
