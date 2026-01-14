package com.epm.common.dto;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyCategoryDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private String color;
    private String icon;
    private Integer displayOrder;
    private Integer domainCount;
    private Integer competencyCount;
    private Boolean isActive;
}
