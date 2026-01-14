package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveDashboardDTO {
    private UUID employeeId;
    private UUID cycleId;
    private String cycleName;
    private String cycleStatus;
    private Integer totalObjectives;
    private Integer validated;
    private Integer pendingValidation;
    private Integer totalWeight;
    private Double averageProgress;
    private Integer overallProgress;
    private Integer smartCompliantCount;
    private Double averageSmartScore;
    private Integer onTrack;
    private Integer onTrackCount;
    private Integer atRisk;
    private Integer atRiskCount;
    private Integer behind;
    private Integer completed;
    private Integer completedCount;
    private Integer notStarted;
    private Map<String, Integer> byCategory;
    private Integer totalKeyResults;
    private Double keyResultsAverageProgress;
    private List<ObjectiveProgressDTO> recentUpdates;
    private List<ObjectiveDTO> objectives;
}
