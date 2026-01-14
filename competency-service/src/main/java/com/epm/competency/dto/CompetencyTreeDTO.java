package com.epm.competency.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencyTreeDTO {
    private List<CategoryTreeNode> categories;
    private Integer totalCompetencies;
}
