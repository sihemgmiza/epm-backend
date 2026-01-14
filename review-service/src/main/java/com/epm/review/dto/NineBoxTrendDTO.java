package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NineBoxTrendDTO {
    private List<String> periods;
    private Map<String, List<Integer>> boxTrends;
    private Map<String, Double> movementRates;
}
