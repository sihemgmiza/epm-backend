package com.epm.competency.dto;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencyCategoryDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private String color;
    private Integer displayOrder;
    private Integer domainCount;
    private Integer competencyCount;
}
