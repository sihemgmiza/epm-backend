package com.epm.competency.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencyDomainDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private UUID categoryId;
    private String categoryName;
    private UUID parentDomainId;
    private String path;
    private Integer displayOrder;
    private Integer competencyCount;
    private List<CompetencyDomainDTO> subDomains;
}
