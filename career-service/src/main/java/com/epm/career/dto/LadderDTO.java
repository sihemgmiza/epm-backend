package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LadderDTO {
    private UUID id;
    private UUID filiereId;
    private String filiereName;
    private String code;
    private String name;
    private String description;
    private Integer minExperienceYears;
    private Integer maxExperienceYears;
    private Boolean isActive;
    private Integer displayOrder;
    private Integer stepCount;
    private List<LadderStepDTO> steps;
}
