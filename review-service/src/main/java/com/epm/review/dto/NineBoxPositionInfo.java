package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NineBoxPositionInfo {
    private Integer performanceRating;
    private Integer potentialRating;
    private String boxLabel;
    private String boxDescription;
    private String recommendedActions;
}
