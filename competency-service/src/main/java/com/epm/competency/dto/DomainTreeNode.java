package com.epm.competency.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainTreeNode {
    private UUID id;
    private String code;
    private String name;
    private Integer competencyCount;
    private List<CompetencyTreeLeaf> competencies;
    private List<DomainTreeNode> subDomains;
}
