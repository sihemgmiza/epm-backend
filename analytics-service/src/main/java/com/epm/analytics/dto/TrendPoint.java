package com.epm.analytics.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrendPoint {
    private LocalDate date;
    private Integer level;
    private String evaluationType;
    private UUID evaluationId;
}
