package com.epm.analytics.dto;

import lombok.*;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TalentSummary {
    private int totalKeyPersons;
    private int atRiskKeyPersons;
    private int highPotentials;
    private Map<String, Integer> nineBoxDistribution;
}
