package com.epm.competency.dto;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencyTreeLeaf {
    private UUID id;
    private String code;
    private String name;
    private Boolean isCritical;
    private Integer maxLevel;
}
