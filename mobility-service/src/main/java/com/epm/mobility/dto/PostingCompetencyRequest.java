package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostingCompetencyRequest {
    private UUID competencyId;
    private Integer requiredLevel;
    private Boolean mandatory;
    private Integer weight;
}
