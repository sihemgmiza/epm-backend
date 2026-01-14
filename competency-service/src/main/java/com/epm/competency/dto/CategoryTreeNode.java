package com.epm.competency.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryTreeNode {
    private UUID id;
    private String code;
    private String name;
    private String color;
    private Integer competencyCount;
    private List<DomainTreeNode> domains;
}
