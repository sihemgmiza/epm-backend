package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CascadeRequest {
    private UUID parentObjectiveId;
    private List<CascadeTargetDTO> targets;
    private Integer defaultWeight;
}
