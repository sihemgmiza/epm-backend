package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CascadeTargetDTO {
    private UUID employeeId;
    private String title;
    private String description;
    private Integer weight;
    private Integer cascadeWeight;
}
