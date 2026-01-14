package com.epm.talent.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RetentionPlanCreateDTO {
    @NotNull private UUID keyPersonId;
    private String flightRiskLevel;
    private BigDecimal flightRiskScore;
    private List<Map<String, Object>> retentionActions;
    private LocalDate reviewDate;
    private String notes;
}
