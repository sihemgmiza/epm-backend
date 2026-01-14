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
public class CompetencyMatchDTO {
    private UUID competencyId;
    private String competencyName;
    private Integer requiredLevel;
    private Integer employeeLevel;
    private Integer matchScore;
    private Boolean isMet;
    private String gap;
}
