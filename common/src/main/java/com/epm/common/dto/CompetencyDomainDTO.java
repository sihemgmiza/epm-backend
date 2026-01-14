package com.epm.common.dto;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyDomainDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private UUID categoryId;
    private String categoryCode;
    private String categoryName;
    private UUID parentId;
    private String parentName;
    private String path;
    private Integer displayOrder;
    private Integer competencyCount;
    private Boolean isActive;
}
