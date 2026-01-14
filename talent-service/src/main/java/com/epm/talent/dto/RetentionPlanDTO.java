package com.epm.talent.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RetentionPlanDTO {
    private UUID id;
    private UUID keyPersonId;
    private String keyPersonName;
    private String flightRiskLevel;
    private BigDecimal flightRiskScore;
    private String status;
    private List<Map<String, Object>> retentionActions;
    private LocalDate reviewDate;
    private String notes;
}
