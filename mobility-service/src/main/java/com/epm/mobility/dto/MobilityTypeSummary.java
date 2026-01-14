package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobilityTypeSummary {
    private Integer lateral;
    private Integer promotion;
    private Integer geographic;
    private Integer functional;
    private Integer international;
    private Integer projectBased;
}
