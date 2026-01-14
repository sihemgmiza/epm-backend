package com.epm.talent.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TalentDashboardDTO {
    private Integer totalKeyPersons;
    private Integer confirmedKeyPersons;
    private Integer withSuccessionPlan;
    private Integer withRetentionPlan;
    private Integer highFlightRisk;
    private BigDecimal averageGlobalScore;
    private Map<String, Integer> keyPersonsByDepartment;
    private Map<String, Integer> keyPersonsByStatus;
    private List<KeyPersonDTO> topKeyPersons;
    private List<KeyPersonAlertDTO> activeAlerts;
}
