package com.epm.ram.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MitigationPlanSummaryDTO {
    private UUID id;
    private String planCode;
    private String title;
    private String status;
    private Integer progressPercentage;
    private LocalDate targetEndDate;
    private Boolean isOnTrack;
}
