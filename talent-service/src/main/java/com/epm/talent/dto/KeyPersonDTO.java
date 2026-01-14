package com.epm.talent.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KeyPersonDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String employeeMatricule;
    private String departmentName;
    private String jobTitle;
    private BigDecimal criticalityScore;
    private BigDecimal rarityScore;
    private BigDecimal impactScore;
    private BigDecimal riskScore;
    private BigDecimal globalScore;
    private String status;
    private LocalDate identifiedDate;
    private LocalDate lastAssessmentDate;
    private String identifiedByName;
    private String justification;
    private Map<String, Object> scoreDetails;
    private Boolean hasSuccessionPlan;
    private Boolean hasRetentionPlan;
}
