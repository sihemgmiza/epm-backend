package com.epm.pdi.dto;

import lombok.*;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainingCatalogStatsDTO {
    private Integer totalTrainings;
    private Integer activeTrainings;
    private Integer upcomingSessions;
    private Integer totalRegistrations;
    private Map<String, Integer> byType;
    private Map<String, Integer> byDeliveryMode;
    private List<TrainingDTO> popularTrainings;
}
