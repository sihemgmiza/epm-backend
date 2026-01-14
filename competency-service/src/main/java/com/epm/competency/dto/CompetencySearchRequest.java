package com.epm.competency.dto;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencySearchRequest {
    private String query;
    private UUID categoryId;
    private UUID domainId;
    private Boolean criticalOnly;
    private Boolean activeOnly = true;
    private Integer page = 0;
    private Integer size = 20;
    private String sortBy = "name";
    private String sortDirection = "ASC";
}
