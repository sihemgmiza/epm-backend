package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyMobilityData {
    private String month;
    private Integer postingsCreated;
    private Integer applicationSubmitted;
    private Integer positionsFilled;
    private Integer internalMoves;
}
