package com.epm.analytics.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SkillTrendRequest {
    private UUID employeeId;
    private UUID departmentId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String category;
    private List<UUID> competencyIds;
}
