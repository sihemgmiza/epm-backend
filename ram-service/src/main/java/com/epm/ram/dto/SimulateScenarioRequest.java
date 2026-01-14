package com.epm.ram.dto;

import lombok.*;

import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SimulateScenarioRequest {
    private UUID scenarioId;
    private Map<String, Object> parameters;
    private List<UUID> affectedEmployees;
    private List<UUID> affectedCompetencies;
}
