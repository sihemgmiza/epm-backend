package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CascadeTreeDTO {
    private ObjectiveSummaryDTO objective;
    private List<CascadeTreeDTO> children;
    private Integer totalWeight;
    private Integer aggregatedProgress;
}
