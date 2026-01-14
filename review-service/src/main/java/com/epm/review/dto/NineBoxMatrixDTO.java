package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NineBoxMatrixDTO {
    private UUID campaignId;
    private String campaignName;
    private Integer totalEmployees;
    private List<NineBoxCellDTO> cells;
    private Map<String, Integer> performanceDistribution;
    private Map<String, Integer> potentialDistribution;
}
