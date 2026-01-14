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
public class PostingCompetencyDTO {
    private UUID id;
    private UUID competencyId;
    private String competencyCode;
    private String competencyName;
    private Integer requiredLevel;
    private Boolean mandatory;
    private Integer weight;
}
